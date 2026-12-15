import base64
from pathlib import Path

assets = Path('assets') / 'tf_logo_1.png'
out = Path('src') / '_logo_b64.py'
if not assets.exists():
    print('MISSING_ASSET')
    raise SystemExit(1)

data = assets.read_bytes()
s = base64.b64encode(data).decode('ascii')
# Write in chunks to avoid extremely long single line issues
content_lines = ['import base64', 'LOGO_B64 = (']
for i in range(0, len(s), 12000):
    part = s[i:i+12000]
    content_lines.append(f"    '{part}'")
content_lines.append(')')
content_lines.append("def get_logo_bytes():\n    return base64.b64decode(''.join(LOGO_B64))\n")
out.write_text('\n'.join(content_lines), encoding='utf-8')
print('WROTE', out)
