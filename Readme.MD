# ClipVault 

![main](./assets/1.png)

A desktop clipboard manager buit with Java Swing !
ClipVault the [Desktop](https://github.com/YousufProjs-exe/ClipVault/releases/) keeps the track of copied text, saves clipboard history and gives you a simple way to search, pin, efit, and also manage what all your ve copied - the clipboard items.
ClipVault the [Web](https://yousufprojs-exe.github.io/ClipVault/) is a web based attempt of mine to create ClipVault - web version only works on the same site, sory.

## Features  

![2](./assets/2.png)

- Automatic Clipboard Monitoring 
- Persistent histroy and track. 
- Search the clipboard 
- Pin items. 
- Edit items.
- Quick actions - copy, edit, pin, unpin, and delete entries. 
- Timestamp. 
- History Limit Customization
- Pause Monitoring. 
- Clear On Exit - toggle on and off ! - ClipVault keep everything save ! 

### Keyboard Shortcuts 
- `Ctrl + F` - Focus Search.
- `Escape` - Clear Search bar and Unfocus.
- `Ctrl + Shift + Delete` - Clear History.
- `Ctrl + Shift + P` - Toggle pinned only view.

## Built with 
- Java 17 
- Java Swing 
- Java AWT 
- WiX Toolset for packaging 

## Build from Source

### Requirements

- JDK 17 or later
- WiX Toolset 3.x (for building the Windows installer)

### Compile

`javac -d build\classes desktop\Main.java desktop\Clipboard.java`

### Package the application

`New-Item -ItemType Directory -Force build\input, dist`
`Copy-Item assets\ClipVault.png build\classes\ClipVault.png -Force`

`jar --create --file build\input\ClipVault.jar --main-class Main -C ``build\classes .`

### Create the Windows installer

`jpackage --type exe --name ClipVault --app-version 1.0.0 --input build\input --main-jar ClipVault.jar --main-class Main --icon assets\ClipVault.ico --dest dist --win-menu --win-shortcut`

## Project Structure

ClipVault/
├── assets/
│   ├── ClipVault.png
│   └── ClipVault.ico
├── desktop/
│   ├── Main.java
│   └── Clipboard.java
├── build/
├── dist/
└── README.md

## License
    MIT
