import subprocess, sys, os

work = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'java')
javaw = 'java'

def run(infile, outfile):
    data = open(os.path.join(work, infile), 'rb').read()
    p = subprocess.run([javaw, '-Dfile.encoding=Cp1251', '-cp', work, 'SimplexMethod'],
                       input=data, capture_output=True)
    raw = p.stdout
    try:
        txt = raw.decode('cp1251')
    except Exception:
        txt = raw.decode('utf-8', 'replace')
    txt = txt.replace('\r\n', '\n')
    open(os.path.join(work, outfile), 'w', encoding='utf-8').write(txt)
    print(infile, '->', outfile, 'exit=', p.returncode, 'stderr=', p.stderr.decode('cp1251', 'replace')[:400])

for inf, outf in [
    ('in_resources_fixed.txt', 'res_fixed.txt'),
    ('in_resources.txt', 'res_buggy.txt'),
    ('in_check_a.txt', 'check_a.txt'),
    ('in_check_b.txt', 'check_b.txt'),
    ('in_check_c.txt', 'check_c.txt'),
]:
    run(inf, outf)
