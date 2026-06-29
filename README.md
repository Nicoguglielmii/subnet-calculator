# Subnet Calculator 🌐
A fast, dependency-free CLI tool that calculates network address, broadcast address, and usable host range from an IP address and CIDR prefix. No libraries, no external APIs — just pure bitwise arithmetic.

![Java](https://img.shields.io/badge/Java-ED8B00?style=flat&logo=openjdk&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-green)

## Features

- **Two modes of use** — run with arguments for quick CLI use, or without for a guided interactive prompt
- **Full input validation** — rejects malformed IPs and out-of-range CIDR values instead of crashing
- **Accurate edge case handling** — correctly distinguishes /31 (point-to-point) and /32 (single host) subnets from regular ranges
- **Usable host count** — calculates the number of assignable addresses in the subnet
- **`--help` flag** — usage instructions available on demand
- **Zero dependencies** — pure Java, no external libraries required

## Demo

```
$ java SubnetCalculator 192.168.1.10 24

--- SUBNET RESULTS ---
IP address:        192.168.1.10/24
Subnet mask:       255.255.255.0
Network address:   192.168.1.0
Broadcast address: 192.168.1.255
First host:        192.168.1.1
Last host:         192.168.1.254
Usable hosts:      254
```

## Getting started

Subnet Calculator has no dependencies and no build step — just the JDK.

```bash
git clone https://github.com/Nicoguglielmii/subnet-calculator.git
cd subnet-calculator
```

## Compile and run

Compile the project:

```bash
javac -d bin src/SubnetCalculator.java
```

Run in CLI mode (recommended — pass IP and CIDR directly):

```bash
java -cp bin SubnetCalculator 192.168.1.10 24
```

Run in interactive mode (no arguments):

```bash
java -cp bin SubnetCalculator
```

Show help:

```bash
java -cp bin SubnetCalculator --help
```


---

## Project structure

```
subnet-calculator/
├── src/
│   └── SubnetCalculator.java   # Source code: validation, calculation, CLI & 
|                               interactive modes
├── bin/                        # Compiled .class files (gitignored)
├── lib/                        # External dependencies (currently empty — 
|                               none required)
└── README.md
```

## How it works

The IP address is converted to a 32-bit integer, and the CIDR prefix is converted into a subnet mask using a bit shift:

```java
subnetMask = 0xFFFFFFFFL << (32 - cidrPrefix)
```

From there, the network and broadcast addresses are derived with simple bitwise operations:

```
networkAddress   = ipAsInt & subnetMask
broadcastAddress = networkAddress | ~subnetMask
```

There's no string parsing involved in the actual subnet math — it's all done at the bit level, which is what makes the calculation both fast and a faithful representation of how subnetting actually works.

## Known limitations

- CIDR `/0` is accepted but the usable host count may overflow `int` range, since it would require representing 2³² addresses. Not relevant in practice (no real network uses a `/0` mask), but worth noting.
- IPv6 is not supported — this tool is IPv4 only.

## Roadmap

Ideas for future improvements — contributions welcome:

- [ ] IPv6 support
- [ ] VLSM (Variable Length Subnet Masking) — split a network into multiple subnets of different sizes
- [ ] Output subnet info as JSON (for scripting use)
- [ ] List all possible subnets for a given CIDR within a network

## License

This project is licensed under the [MIT License](LICENSE).# subnet-calculator
