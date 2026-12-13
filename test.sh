#!/bin/bash
set -eu
cd "$(dirname "$0")"
java -jar "${ECJ:-../ecj.jar}" -1.8 -proc:none -d out/tests src/Access.java src/Press.java src/Backup.java tests/Check.java
java -cp out/tests local.keyport.tv.Check
