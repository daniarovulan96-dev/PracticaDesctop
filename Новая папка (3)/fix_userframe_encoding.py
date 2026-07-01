import pathlib
import re

path = pathlib.Path("src/ui/UserFrame.java")
text = path.read_text(encoding="utf-8")
string_literal = re.compile(r'"(?:\\.|[^"\\])*"')


def fix_literal(match):
    literal = match.group(0)
    inner = literal[1:-1]
    if not any(marker in inner for marker in ("Р", "С", "в", "р")):
        return literal
    try:
        fixed = inner.encode("cp1251").decode("utf-8")
    except (UnicodeError, UnicodeEncodeError, UnicodeDecodeError):
        fixed = inner
    fixed = fixed.replace("👓 ", "").replace("👓", "Очки")
    fixed = fixed.replace("\\", "\\\\").replace('"', '\\"')
    return '"' + fixed + '"'


text = string_literal.sub(fix_literal, text)
path.write_text(text, encoding="utf-8")
