<p align="center">
  <img src="images/icon.png" alt="ARILIB" width="128">
</p>

# ARILIB

<div style="display: flex; flex-direction: column;align-items: center;">

[![License: MITNC-1.0](https://img.shields.io/badge/License-MITNC--1.0-red.svg)](https://github.com/the-shop/mitnc/blob/main/LICENSE)
[![Java](https://img.shields.io/badge/Java-21%2B-lightgrey?logo=java)](https://adoptium.net/)
[![Folia](https://img.shields.io/badge/Folia-1.21%2B-cyan)](https://papermc.io/software/folia/)
[![PaperMC](https://img.shields.io/badge/PaperMC-1.21%2B-cyan)](https://papermc.io/software/paper/)

[![ARILIB](https://img.shields.io/github/v/release/SuperArilo/ARILIB?label=ARILIB&color=brightgreen)](https://github.com/SuperArilo/ARILIB/releases)
[![Modrinth](https://img.shields.io/modrinth/v/Y80qG4r9?label=Modrinth&color=brightgreen)](https://modrinth.com/mod/arilib)

[![Vault](https://img.shields.io/badge/Vault-Required-orange)](https://github.com/MilkBowl/Vault)
</div>

✨ A prerequisite library plugin that works on both **PaperMC** and **Folia** server cores, compatible with 1.21+  
📦 Provides shared services and plugin integrations consumed by downstream plugins

## 📦 About

ARILIB is a **prerequisite library plugin**. It registers shared services at runtime so downstream plugins can consume them without re-implementing everything, and it must be loaded **before** the plugins that depend on it.

## 🛠️ Installation Guide

### Requirements
- PaperMC or Folia 1.21+ server core
- Java 21 or higher
- [Vault](https://github.com/MilkBowl/Vault) (required prerequisite)

### Installation Steps
1. Place ARILIB into the `plugins/` directory — load it **before** the plugins that depend on it
2. Restart the server
