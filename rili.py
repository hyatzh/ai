# -*- coding: utf-8 -*-
import pandas as pd
from datetime import datetime
import re
from pathlib import Path

SRC = "/Users/admin/work_cloud_note/z_private/mba/0_中财/2025-2026学年第一学期MBA课表（2025在职10班（周末））的副本.xls"        # 你的课表
SHEET = 0                   # 第一个 sheet
ACADEMIC_YEAR = 2025        # 学年
OUT_ICS = "/tmp/课表10班_华为日历导入.ics"

def first_data_row(d):
    for i in range(min(10, len(d))):
        s = str(d.iloc[i, 0])
        if re.search(r"\d{1,2}\.\d{1,2}", s):  # 9.8 / 9.8/9.15
            return i
    return 0

def clean_course_name(name):
    s = str(name) if pd.notna(name) else ""
    return re.sub(r"^\s*\d+\s*", "", s).strip()

def extract_dates(cell):
    s = str(cell)
    s = re.sub(r"（周[一二三四五六日天]）", "", s).strip()
    parts = [p.strip() for p in s.split("/") if p.strip()]
    out = []
    for p in parts:
        m = re.match(r"^(\d{1,2})\.(\d{1,2})$", p)
        if m:
            out.append((int(m.group(1)), int(m.group(2))))
    return out

def parse_time_range(time_str):
    if not isinstance(time_str, str):
        return None, None
    t = time_str.strip().replace("—", "-").replace("–", "-")
    if "--" in t:
        a, b = t.split("--", 1)
    elif "-" in t:
        a, b = t.split("-", 1)
    else:
        return None, None
    return a.strip(), b.strip()

def fold_long_line(value):
    s = (value or "").replace("\r\n", "\\n").replace("\n", "\\n")
    lines = []
    while len(s) > 75:
        lines.append(s[:75])
        s = " " + s[75:]
    lines.append(s)
    return "\n".join(lines)

def make_ics(df):
    ics = [
        "BEGIN:VCALENDAR",
        "VERSION:2.0",
        "PRODID:-//MBA课表-P5//CN//",
        "CALSCALE:GREGORIAN",
    ]
    now_stamp = datetime.utcnow().strftime("%Y%m%dT%H%M%SZ")
    events = 0
    for _, row in df.iterrows():
        course = str(row.get("课程名称", "")).strip()
        if not course:
            continue
        dates = extract_dates(row.get("上课日期", ""))
        start_str, end_str = parse_time_range(row.get("上课时间", ""))
        if not dates or not start_str or not end_str:
            continue
        period = str(row.get("时段", "")).strip()
        loc = str(row.get("授课地点", "")).strip() if "授课地点" in df.columns else ""
        remark = str(row.get("备注", "")).strip() if "备注" in df.columns else ""
        for (mm, dd) in dates:
            start_dt = datetime.strptime(f"{ACADEMIC_YEAR}-{mm:02d}-{dd:02d} {start_str}", "%Y-%m-%d %H:%M")
            end_dt = datetime.strptime(f"{ACADEMIC_YEAR}-{mm:02d}-{dd:02d} {end_str}", "%Y-%m-%d %H:%M")
            uid = f"{start_dt.strftime('%Y%m%dT%H%M%S')}-{abs(hash(course+period+loc))%10**6}@mba-p5"
            summary = f"{course}（{period}）" if period else course
            desc = f"备注: {remark}" if remark else ""
            ics += [
                "BEGIN:VEVENT",
                f"UID:{uid}",
                f"DTSTAMP:{now_stamp}",
                f"DTSTART;TZID=Asia/Shanghai:{start_dt.strftime('%Y%m%dT%H%M%S')}",
                f"DTEND;TZID=Asia/Shanghai:{end_dt.strftime('%Y%m%dT%H%M%S')}",
                f"SUMMARY:{fold_long_line(summary)}",
                f"LOCATION:{fold_long_line(loc)}" if loc else "LOCATION:",
                f"DESCRIPTION:{fold_long_line(desc)}" if desc else "DESCRIPTION:",
                "END:VEVENT",
            ]
            events += 1
    ics.append("END:VCALENDAR")
    return "\n".join(ics), events

if __name__ == "__main__":
    import pandas as pd
    # 读取原始
    raw = pd.read_excel(SRC, sheet_name=SHEET, engine="openpyxl")
    # 自动定位数据起始行
    start = first_data_row(raw)
    df = raw.iloc[start:, :6].reset_index(drop=True).copy()
    df.columns = ["上课日期","时段","上课时间","课程名称","授课地点","备注"]
    # 填充日期 & 去编号
    df["上课日期"] = df["上课日期"].ffill()
    df["课程名称"] = df["课程名称"].apply(clean_course_name)
    ics_text, n = make_ics(df)
    Path(OUT_ICS).write_text(ics_text, encoding="utf-8")
    print(f"生成 {OUT_ICS}，共 {n} 条事件")
