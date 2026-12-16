# Reinforcement Learning Systems Concepts

The example is a deterministic energy simulation. No RL algorithm or DL4J dependency is introduced yet.

Expected output: 24 hourly demand and solar observations, followed by daily totals.

## Build and run

Requires JDK 21 and Maven 3.9+.

```sh
mvn clean verify
java -cp rl-examples/rl-example-energy-management/target/classes com.pprdsystems.rl.examples.energy.Driver
```




