#!/usr/local/bin/bash
for j in *
do
  #update the project in directory $j 
  echo "updating project: ${j}"
  svn update $j
done
