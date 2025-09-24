#!/bin/bash

for file in $(find $1 -type f -name "*.kt"); do
  sed -i 's/com.meshguard.android/com.meshguard.meshguard/g' $file
done
