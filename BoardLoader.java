//package edu.txst.project;
/*
 * HOW TO COMPILE AND RUN (from the folder that contains these .java files):
 *
 *   Compile:  javac -d out *.java
 *   Run:      java -cp out edu.txst.project.MazeGUI
 *
 * Then choose Game > Open and select level1.csv, level2.csv or level3.csv.
 */
public interface BoardLoader {
	Board load(String filename);
}
