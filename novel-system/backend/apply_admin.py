import subprocess

with open('d:\\code\\novel-system\\backend\\restore_admin.sql', 'r') as f:
    sql = f.read()

mysql_proc = subprocess.Popen(['mysql', '-uroot', '-p123456', 'novel_system'],
                             stdin=subprocess.PIPE, stderr=subprocess.PIPE, text=True)
stdout, stderr = mysql_proc.communicate(input=sql + '\n')

print("Update result:", mysql_proc.returncode)
if stderr:
    print("Stderr:", stderr)

verify = subprocess.run(['mysql', '-uroot', '-p123456', 'novel_system', '-e',
                        "SELECT id, username FROM user WHERE id=1;"], capture_output=True, text=True)
print(verify.stdout)