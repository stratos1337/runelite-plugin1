# Plugin1

A sideloadable RuneLite plugin starter scaffolded from the official [example-plugin](https://github.com/runelite/example-plugin) template.

## Develop / run locally

Requires **JDK 11+** (the project compiles with `--release 11`).

```bash
./gradlew run
```

This launches the RuneLite client in **Developer Mode** with this plugin loaded as a builtin.

Alternatively, enable Developer Mode in the RuneLite client and sideload the plugin from the Plugin Hub external plugins flow, or use `./gradlew shadowJar` and load the built jar.

## Build

```bash
./gradlew compileJava
# or
./gradlew build
```
