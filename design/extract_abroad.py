# Builds design/abroad_data.js from Abroad.kt so the preview uses the app's exact data.
import re, json, sys
s = open(sys.argv[1]).read()
countries = []
for m in re.finditer(r'Country\("(\w+)", "([^"]+)", "([^"]+)", "(\w+)", "(\w+)", "([^"]+)", listOf\((.*?)\)\),\n', s):
    em = re.findall(r'"([^"]+)" to "([^"]+)"', m.group(7))
    countries.append(dict(id=m.group(1), my=m.group(2), flag=m.group(3), lang=m.group(4), cur=m.group(5), sym=m.group(6), em=em))
groups = re.findall(r'"([^"]+)"', re.search(r'val groups = listOf\((.*?)\)', s).group(1))
phrases = []
for m in re.finditer(r'p\((\d), "([^"]+)",(.*?)\)\),\n', s, re.S):
    t = {k: [a, b] for k, a, b in re.findall(r'"(\w+)" to \("([^"]*)" to "([^"]*)"\)', m.group(3) + ')')}
    assert len(t) == 6, m.group(2)
    phrases.append(dict(g=int(m.group(1)), my=m.group(2), t=t))
open(sys.argv[2], 'w').write('const ABROAD = ' + json.dumps(dict(countries=countries, groups=groups, phrases=phrases), ensure_ascii=False) + ';\n')
print(len(countries), len(phrases))
