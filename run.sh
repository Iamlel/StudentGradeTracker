#!/bin/bash

mkdir build
javac -d build $(find src -name '*.java') || {
	echo "Compile failed."
	exit 1
}
java -cp build tracker.StudentGradeTracker
