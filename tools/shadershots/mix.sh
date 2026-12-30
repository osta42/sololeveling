#!/bin/sh
# A preset with some settings changed: sh mix.sh base.txt changes.txt > new.txt
awk -F= 'NR==FNR{v[$1]=$0;o[++n]=$1;next} ($1 in v){print v[$1];d[$1]=1;next} {print} END{for(i=1;i<=n;i++)if(!(o[i] in d)){print v[o[i]];d[o[i]]=1}}' "$2" "$1"
