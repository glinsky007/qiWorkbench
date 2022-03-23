#!/usr/local/bin/bash

for j in `ls $1`
do
  ln -s ${1}${j} ${j}
done
