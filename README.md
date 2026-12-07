# Urban Wildlife Rescue Coordination System

This is my CM2601 Coursework 2 project, made in plain Java.

Author: Y A Sithil Nethsuka Yapa (RGU 2609816)

It's a small console program for a wildlife rescue group. You can report an
injured or trapped animal (a bird, reptile or mammal), and the program works out
how urgent it is. You can also add rescue teams, and it helps you pick a team
that can handle the animal and send them to it. You can keep track of each rescue
until it's done, and everything gets saved to files so it's still there next time.

To run it on Windows, double-click `run.bat`, or run `sh run.sh` on Linux or Mac.
You need Java installed. Then just pick options from the menu by typing their number.

I also wrote some tests to check it all works. To run them:

```
javac -d out -sourcepath src src/wildrescue/tests/AllTests.java
java -cp out wildrescue.tests.AllTests
```

The code is in the `src` folder, and the saved teams and incidents are in the
`data` folder.
