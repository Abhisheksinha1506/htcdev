# HTCDev Open-Source & Device Archive

A local archive of **HTCDev** open-source releases (2010–2015), including Android kernel and platform source packages, the **HTC Power To Give** distributed-computing application, legacy BlueZ Bluetooth stack sources, stock Nexus One factory images, and HTC USB drivers.

> **Upstream Notice:** HTC hosts these packages on the [HTCdev Downloads Portal](https://www.htcdev.com/devcenter/downloads) (scheduled to cease operations on December 31, 2026).
>
> **Large Files:** Files exceeding GitHub's 100 MiB limit are excluded via `.gitignore` and documented in [LARGE_FILES.md](LARGE_FILES.md).


![htcdev-open-source-archive Architecture](docs/architecture.svg)

<details>
<summary>Technical Architecture &amp; Audit Flowchart (Mermaid)</summary>

```mermaid
flowchart TB
    subgraph Entry["1. Entry & Interface (C/C++)"]
        UI["zipfile.c, zipfile.c"]
    end
    subgraph Core["2. Audited Code Modules"]
        Logic["filterlist_struct, filelist_struct, flist, zlist"]
    end
    subgraph Data["3. State, Assets & Integrations"]
        Store["Local Runtime"]
        Audit["[AUDIT] No CI/CD workflow (.github/workflows)"]
    end
    UI -->|"Invokes / Events"| Logic
    Logic -->|"Reads / Writes"| Store
    Logic -.->|"Audit Finding"| Audit
```

</details>

---
## Repository Contents

### 1. Android Kernel & Platform Sources
Each directory contains the compressed source archive(s) alongside HTC's `Readme.txt` (or device-specific readme) with the `defconfig` target, AOSP toolchain requirements, and `make` build steps.

| Directory | Device / Codename | Kernel / Package Details |
|---|---|---|
| `a52dtul-3.10.49-gccc14c2` | HTC Desire 820 (`a52dtul`, ARM64) | Linux `3.10.49` (`a52dtul_defconfig`, `aarch64-linux-android-4.9`) + `platform.tar.gz` |
| `a5dug-3.4.0-gfde97ee` | HTC Desire 816 Dual SIM (`a5dug`) | Linux `3.4.0` + `platform.tar.gz` |
| `a5ul-3.4.0-gd5022b4` | HTC Desire 816 (`a5ul`) | Linux `3.4.0` + `platform-3.4.0-gd5022b4.tar.gz` |
| `endeavor-ics-qmr-2.6.39-69960c7` | HTC One X (`endeavor`, ICS) | Linux `2.6.39` |
| `endeavoru-ics-mr-2.6.39-090b42e` | HTC One X (`endeavoru`, ICS) | Linux `2.6.39` |
| `endeavoru-jb-crc-3.1.10-a4f2a44` | HTC One X (`endeavoru`, Jelly Bean) | Linux `3.1.10` |
| `endeavoru-jb-crc-3.1.10-e8d900a` | HTC One X (`endeavoru`, Jelly Bean) | Linux `3.1.10` |
| `m7-3.4.10-829309a` | HTC One (`m7`) | Linux `3.4.10` |
| `m7-3.4.10-9502bc1` | HTC One (`m7`) | Linux `3.4.10` |
| `m7-jb-crc-3.4.10-b91aaea` | HTC One (`m7`, Jelly Bean) | Linux `3.4.10` |
| `m7-jb-crc-3.4.10-cl162357` | HTC One (`m7`, Jelly Bean) | Linux `3.4.10` |
| `m7-jb-crc-3.4.10-cl170484` | HTC One (`m7`, Jelly Bean) | Linux `3.4.10` |
| `m7-jb-crc-3.4.10-cl177101` | HTC One (`m7`, Jelly Bean) | Linux `3.4.10` |
| `m7-jb-crc-3.4.10-eb45596` | HTC One (`m7`, Jelly Bean) | Linux `3.4.10` |
| `m7ul-3.4.10-gcdec5f9` | HTC One (`m7ul`) | Linux `3.4.10` + `external-iproute2.tar.gz` + `external-iptables.tar.gz` |
| `m7ul-3.4.10-jb-crc-ddcfb8c` | HTC One (`m7ul`, Jelly Bean) | Linux `3.4.10` |
| `m7ul-jb-crc-3.4.10-24b0b2a` | HTC One (`m7ul`, Jelly Bean) | Linux `3.4.10` |
| `m7ul-jb-crc-3.4.10-42e6c45` | HTC One (`m7ul`, Jelly Bean) | Linux `3.4.10` |
| `m7ul-jb-crc-3.4.10-87f8d97` | HTC One (`m7ul`, Jelly Bean) | Linux `3.4.10` |
| `m7ul-jb-crc-3.4.10-e503309` | HTC One (`m7ul`, Jelly Bean) | Linux `3.4.10` |
| `m7wls-jb-crc-3.4.10-eb45596` | HTC One Sprint (`m7wls`, Jelly Bean) | Linux `3.4.10` |
| `m7wlv-3.4.10-gf0eee57` | HTC One Verizon (`m7wlv`) | Linux `3.4.10` + `external-iproute2.tar.gz` + `external-iptables.tar.gz` |
| `m8eyeuhl-3.4.0-g74f67b6` | HTC One M8 Eye (`m8eyeuhl`) | Linux `3.4.0` (`m8wl_defconfig`, `arm-eabi-4.7`) + `platform.tar.gz` |
| `ville-crc-3.0.8-acbd474` | HTC One S (`ville`) | Linux `3.0.8` |
| `ville-ics-crc-3.0.8-66029b2` | HTC One S (`ville`, ICS) | Linux `3.0.8` |

---

### 2. HTC Power To Give (`hptg-*`)
Three release snapshots of **HTC Power To Give**, an Android volunteer-computing app built on **BOINC** that donates idle/charging smartphone CPU cycles to scientific research projects:

| Directory | Components |
|---|---|
| `hptg-1.0.755684` | `boinc-htc-open-140224`, `common-ui-open`, `htc-power-to-give-140224` |
| `hptg-1.1.763718` | `boinc-htc-open-140224`, `common-ui-open`, `htc-power-to-give`, `readme.txt` |
| `hptg-1.1.772529` | `boinc-htc-open-140411`, `common-ui-open`, `htc-power-to-give-140411` |

**Upstream BOINC Repository:**
- Legacy remote: `git://boinc.berkeley.edu/boinc-v2.git`
- Current GitHub: https://github.com/BOINC/boinc

---

### 3. Legacy Bluetooth Stack Sources (BlueZ)
| Directory | Description |
|---|---|
| `bravo_bt` | Bluetooth `external` and `vendor` source trees for HTC Desire (`bravo`) |
| `htc_desire_bluez` | `bluez`, `dtunc_bz4`, and `include` sources for HTC Desire |
| `htc_evo_4g_bluez` | BlueZ stack sources for HTC EVO 4G |

---

### 4. Device Firmware & USB Drivers
| Directory | Description |
|---|---|
| `Nexus_One_EPE54B_ATT` | AT&T Nexus One (`mahimahi` / `nexusone`, build `EPE54B`) images: `boot.img`, `recovery.img`, `system.img`, `userdata.img`, `android-info.txt` (also archived as `Nexus_One_EPE54B_ATT.tar.gz`) |
| `USB_driver_20101122_release` | Windows USB drivers (`ADB_fastboot` and `RNDIS`) (also archived as `USB_driver_20101122_release.tar.gz`) |

---

## Building from Source

### Android Kernels
Refer to the `Readme.txt` inside each kernel directory. Typical flow:
```bash
export ARCH=arm              # or arm64 for a52dtul
export SUBARCH=arm           # or arm64 for a52dtul
export CROSS_COMPILE=arm-eabi-
make <device_defconfig>
make -j4
```
Outputs `arch/arm/boot/zImage` (or `arch/arm64/boot/Image`) and `./driver/*.ko` kernel modules.

### HTC Power To Give
Per `hptg-1.1.763718/readme.txt`:
1. Install the Android SDK with **Android 4.2.2 (API 17)** and **Android 4.3 (API 18)** platforms.
2. Install **Apache Ant** and set `ANT_HOME`, `ANDROID_HOME`, and `PATH`.
3. From `htc-power-to-give/1.1/mainline`, run:
   ```bash
   ant clean debug
   ```
   The debug APK is generated at `bin/SplashActivity-debug.apk`.
