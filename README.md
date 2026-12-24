# ClassyCraft

ClassyCraft is a desktop editor for UML class diagrams, written in Java with Swing. You draw classes,
interfaces and enums, connect them, and turn the result into a picture, a printed page or Java code that
compiles.

![The editor with a class diagram of a web shop](docs/screenshots/diagram.png)

## Run it

You need JDK 21 or newer. Maven is not needed; the wrapper downloads it.

```sh
./mvnw compile exec:java
```

On Windows, write `mvnw.cmd` instead of `./mvnw`.

To get one jar that contains everything:

```sh
./mvnw package
java -jar target/classycraft.jar
```

The jar also takes a project to open. There is one to try:

```sh
java -jar target/classycraft.jar examples/web-shop.classyp
```

## What it can do

**Projects.** Several projects can be open at once. A project contains packages, packages contain diagrams
and other packages. Everything can be renamed, described and removed in the tree. Saving and exporting work on
the project in the title of the window, which is the one you last selected or changed.

**Diagrams.**
- Classes, abstract classes, interfaces and enums with attributes, constructors, methods and type parameters.
- Generalization, aggregation, composition and dependency. Connections that Java could not express, such as a
  circle of parents, are refused with the reason.
- Click, Ctrl+click and lasso selection; move, resize, rotate, align, distribute and automatic arrangement.
- Cut, copy, paste and duplicate, also between diagrams; colours, line width, font and size.
- A class that is renamed gets its new name in every attribute, parameter and method that uses it.
- Zoom with Ctrl and the wheel, and zoom to fit.

**Undo and redo** for every change to a project, up to 500 steps. If the change is in a diagram that is not
visible, that diagram is opened.

**Templates.** Six design patterns are built in. Any diagram can be saved as a template of your own.

**Export.** PNG, JPEG or GIF, printing, and Java code. The code has packages, imports, fields, constructors,
inheritance and stubs for inherited abstract methods. If the diagram has a problem that would not compile, all
problems are listed and nothing is written. A new export replaces only files that are still as the last one wrote
them. If you have filled in a class, your file stays and the new code is put next to it, in a file that ends in
`.new`. The export does not follow links, so it cannot change files outside its folder.

**Files.** Projects are JSON files (`.classyp`). A file is written completely before it replaces the old one,
and a damaged file gives a message without touching the open projects. ClassyCraft asks before it replaces a file
that another program has changed in the meantime.

| | |
|---|---|
| ![Editing a class](docs/screenshots/class-editor.png) | ![The template gallery](docs/screenshots/template-gallery.png) |

### Keys

| Key | What it does | Key | What it does |
|---|---|---|---|
| Ctrl+N, O, S | New, open, save | Ctrl+Z, Y | Undo, redo |
| Ctrl+Shift+S | Save as | Ctrl+X, C, V, D | Cut, copy, paste, duplicate |
| Ctrl+E, J, P | Picture, Java code, print | Ctrl+A, Delete or Backspace | Select all, delete |
| Ctrl+Shift+P, D | Add package, diagram | F2, F4, F7 | Rename, edit element, colours and font |
| Ctrl+T | Insert a template | Ctrl+R | Rotate by 90° |
| Ctrl+Shift+L | Arrange the diagram | Ctrl+ =, -, 0, 9 | Zoom in, out, actual size, fit |
| Escape | Close a menu, cancel a drag, back to the select tool | F1 | About |

On a Mac, use Cmd instead of Ctrl. The F keys may need the Fn key there, but everything they do is also in the
menus.

## Settings

ClassyCraft keeps its settings, your templates and the log (`log.txt`) in `.classycraft` in your home folder.
Another folder can be chosen with the environment variable `CLASSYCRAFT_HOME`, or with
`-Dclassycraft.home=folder` in front of `-jar`.

## How it is built

The code follows Model-View-Controller. The packages are in `src/main/java/io/github/luka380/classycraft`:

| Package | Content |
|---|---|
| `repository` | The model: the project tree, the elements and the rules they must follow |
| `command` | Every change of the model, with undo |
| `controller` | Turns what the user wants into commands |
| `state` | What the mouse does with each tool |
| `painter` | Draws elements; also used for pictures and paper |
| `view`, `action` | The window, dialogs, menus and shortcuts |
| `storage` | Project files, templates and settings |
| `export` | Pictures, printing and Java code |
| `message` | Messages for the user and the loggers |
| `core` | Puts the parts together |

It was made for a course on software design, so the patterns are used on purpose:

| Pattern | Where |
|---|---|
| Composite | `ClassyNode` and `ClassyNodeComposite`: the project tree |
| Observer | `Publisher` and `Subscriber`: tree, tabs and painters follow the model |
| Command | `Command` and `CommandManager`: undo and redo |
| State | `State` and `StateManager`: one state for each tool |
| Factory method | `NodeFactory`: projects, packages and diagrams |
| Abstract factory | `ElementFactory`: elements and connections |
| Simple factory | `LoggerFactory`: console and file logger |
| Template method | `InterclassPainter`, `FormDialog` |
| Mediator | `PackageView`: between tabs, tools and states |

A project file can only contain the records listed in `storage/FileFormat`. It cannot make the program run other
code, and everything in it passes the same checks as input from the user.

## Tests

```sh
./mvnw verify
```

This runs the tests that need no screen. Among them:
- random sequences of changes are undone step by step to the start and done again to the end;
- 600 random projects are exported and compiled with the real Java compiler;
- thousands of files are damaged at random; each one must give a message or a project that works.

The GUI tests start the real window and use the real mouse and keyboard. They run in a container with a virtual
screen, so they do not disturb your desktop. A second, small screen shows that every dialog fits on 800 x 600.
This needs Docker and runs all other tests too:

```sh
gui-tests/run-in-docker.sh
```

GitHub Actions runs both.

## Limits

- An interface has methods but no constants.
- Methods cannot have type parameters of their own, and type parameters cannot have bounds (`T extends X`).
- An enum has values only. Fields and methods come from its connections.
- Generalization works between elements of the same diagram. Other diagrams are reached through the types of
  attributes and parameters.
- The Java export knows all public classes of Java 21, but no other libraries.
- Exported methods are empty: they return `null`, `0` or `false`.
- There is no import from Java code.
- Opening a project clears the undo history, and the folder chosen for a project is not saved in its file.
- Files from the first version of ClassyCraft cannot be opened.
- The window was tested on Linux. It should work on Windows and macOS, but nobody has tested it there yet. This
  includes the parts that are different on a Mac: its file windows, its application menu and the icon in the Dock.

## Credits

Built by Luka Savic and Marija Simić as a university project; finished and polished afterwards by Luka Savic.

The icons are drawn by the program itself (`view/Icons.java`). The application uses
[Jackson](https://github.com/FasterXML/jackson) and [FlatLaf](https://www.formdev.com/flatlaf/), both under the
Apache License 2.0.
