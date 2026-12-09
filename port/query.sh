#!/usr/bin/env bash
# Prints signatures of the classes listed in port/query.txt (porting aid).
set -u
CP=$(gradle -q printClasspath | sed -n 's/^CP=//p')
: > /tmp/classes.txt
for j in ${CP//:/ }; do case "$j" in *.jar) unzip -Z1 "$j" | grep '\.class$' | sed 's/\.class$//; s#/#.#g' >> /tmp/classes.txt;; esac; done
while read -r kind arg; do
  case "$kind" in
    find) echo "### find $arg"; grep -E "$arg" /tmp/classes.txt | sort -u | head -40;;
    show) echo "### show $arg"; javap -cp "$CP" "$arg" 2>&1;;
    priv) echo "### priv $arg"; javap -p -s -cp "$CP" "$arg" 2>&1;;
    code) cls=${arg%% *}; m=${arg#* }; echo "### code $arg"; javap -p -c -cp "$CP" "$cls" 2>&1 | awk -v m="$m(" 'index($0,m) && /\);$/ {on=1} on {print} on && /^$/ {on=0}';;
  esac
done < port/query.txt
