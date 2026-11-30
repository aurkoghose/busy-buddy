BusyBuddy.jar: src/Main.class 
	jar cfe BusyBuddy.jar Main -C src Main.class

%.class: %.java
	javac $<

run: BusyBuddy.jar
	mkdir -p data
	java -jar BusyBuddy.jar

clean:
	rm -rf src/*.class BusyBuddy.jar
