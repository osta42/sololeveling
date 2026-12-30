#!/bin/sh
# Every name and value in a preset checked against the shader's own option lists.  sh check-preset.sh <preset.txt> <shaders folder>
find "$2/lib" -name "*.glsl" -exec cat {} + | tr -d '\r' > "${TMPDIR:-/tmp}/opts.$$"
tr -d '\r' < "$1" | grep -E '^[A-Za-z]' | awk -F= -v O="${TMPDIR:-/tmp}/opts.$$" '
BEGIN { while ((getline l < O) > 0) {
  if (match(l, /^[ \t]*(\/\/)?[ \t]*#define[ \t]+[A-Za-z0-9_]+/)) { t=substr(l,RSTART,RLENGTH); n=t; sub(/.*[ \t]/,"",n); rest=substr(l,RSTART+RLENGTH) }
  else if (match(l, /^[ \t]*const (int|float|bool) [A-Za-z0-9_]+/)) { t=substr(l,RSTART,RLENGTH); n=t; sub(/.*[ \t]/,"",n); rest=substr(l,RSTART+RLENGTH) }
  else continue
  known[n]=1
  if (match(rest, /\[[^]]*\]/)) vals[n]=vals[n] " " substr(rest,RSTART+1,RLENGTH-2) " "
  sub(/^[ \t=]*/,"",rest); split(rest,d,/[ ;\t]/); if (d[1]!="" && d[1]!~/^\/\//) vals[n]=vals[n] " " d[1] " " } }
{ c++; if (seen[$1]++) { print "TWICE", $1; bad++ } if (!($1 in known)) { print "UNKNOWN", $1; bad++ }
  else if (vals[$1]=="") { if ($2!="true" && $2!="false") { print "NOT A SWITCH VALUE", $0; bad++ } }
  else if (index(vals[$1], " " $2 " ")==0) { print "BAD VALUE", $0; bad++ } }
END { print c " settings, " bad+0 " bad"; exit bad>0 }'
r=$?; rm -f "${TMPDIR:-/tmp}/opts.$$"; exit $r
