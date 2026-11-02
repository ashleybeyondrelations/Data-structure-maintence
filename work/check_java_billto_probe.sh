#!/bin/sh
set -eu
JAVA=/usr/lib/jvm/java-25-openjdk-amd64/bin/java
"$JAVA" --add-modules jdk.compiler -m jdk.compiler/com.sun.tools.javac.Main -d outputs/java-feasibility/classes outputs/java-feasibility/src/probe/beanAR2011.java outputs/java-feasibility/src/probe/editAR2011MASTER.java outputs/java-feasibility/src/probe/ProbeValidation.java
"$JAVA" -Djava.awt.headless=true -cp outputs/java-feasibility/classes probe.ProbeValidation
