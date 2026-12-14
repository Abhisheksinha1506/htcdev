# Skipped Large Files (> 100 MiB)

GitHub enforces a strict **100 MiB** per-file limit for regular Git objects. The following files in the local HTCDev archive exceed 100 MiB and are excluded via [`.gitignore`](.gitignore).

All of these packages originate from the [HTCdev Downloads Portal](https://www.htcdev.com/devcenter/downloads) (or upstream BOINC for `.git` packfiles).

---

## Excluded Archives & Disk Images

| File Path | Size | Description & Purpose |
|---|---|---|
| `a52dtul-3.10.49-gccc14c2/platform.tar.gz` | 375.20 MiB | Userspace/platform source package for **HTC Desire 820 (`a52dtul`)**, paired with the `3.10.49` kernel. |
| `m8eyeuhl-3.4.0-g74f67b6/platform.tar.gz` | 330.21 MiB | Userspace/platform source package for **HTC One M8 Eye (`m8eyeuhl`)**, paired with the `3.4.0` kernel. |
| `endeavoru-jb-crc-3.1.10-e8d900a/endeavoru-jb-crc-3.1.10-e8d900a.tar.gz` | 121.48 MiB | Linux `3.1.10` kernel source archive for **HTC One X (`endeavoru`, Jelly Bean)**, build `e8d900a`. |
| `endeavoru-jb-crc-3.1.10-a4f2a44/endeavoru-jb-crc-3.1.10-a4f2a44.tar.gz` | 121.46 MiB | Linux `3.1.10` kernel source archive for **HTC One X (`endeavoru`, Jelly Bean)**, build `a4f2a44`. |
| `a52dtul-3.10.49-gccc14c2/448_kernel_a52dtul-3.10.49-gccc14c2.tar.gz` | 116.86 MiB | Linux `3.10.49` ARM64 kernel source archive for **HTC Desire 820 (`a52dtul`)** (`a52dtul_defconfig`, `aarch64-linux-android-4.9`). |
| `Nexus_One_EPE54B_ATT/system.img` | 115.67 MiB | Android `system` partition image for the **AT&T Nexus One (`mahimahi` / `nexusone`, build `EPE54B`)**. Note: `Nexus_One_EPE54B_ATT.tar.gz` (67 MiB) is included in this repo and contains `system.img`. |
| `m8eyeuhl-3.4.0-g74f67b6/m8eyeuhl-3.4.0-g74f67b6.tar.gz` | 114.67 MiB | Linux `3.4.0` kernel source archive for **HTC One M8 Eye (`m8eyeuhl`)** (`m8wl_defconfig`, `arm-eabi-4.7`). |
| `endeavoru-ics-mr-2.6.39-090b42e/endeavoru-ics-mr-2.6.39-090b42e.tar.gz` | 111.63 MiB | Linux `2.6.39` kernel source archive for **HTC One X (`endeavoru`, ICS)**, build `090b42e`. |
| `endeavor-ics-qmr-2.6.39-69960c7/endeavor-ics-qmr-2.6.39-69960c7.tar.gz` | 111.57 MiB | Linux `2.6.39` kernel source archive for **HTC One X (`endeavor`, ICS)**, build `69960c7`. |
| `a5dug-3.4.0-gfde97ee/a5dug-3.4.0-gfde97ee.tar.gz` | 107.96 MiB | Linux `3.4.0` kernel source archive for **HTC Desire 816 Dual SIM (`a5dug`)**. |
| `a5ul-3.4.0-gd5022b4/a5ul-3.4.0-gd5022b4.tar.gz` | 107.27 MiB | Linux `3.4.0` kernel source archive for **HTC Desire 816 (`a5ul`)**. |
| `m7ul-jb-crc-3.4.10-87f8d97/m7-jb-crc-3.4.10-87f8d97.tar.gz` | 103.22 MiB | Linux `3.4.10` kernel source archive for **HTC One (`m7ul`, Jelly Bean)**, build `87f8d97`. |
| `m7wlv-3.4.10-gf0eee57/m7wlv-3.4.10-gf0eee57.tar.gz` | 100.25 MiB | Linux `3.4.10` kernel source archive for **HTC One Verizon (`m7wlv`)**, build `gf0eee57`. |
| `m7ul-3.4.10-gcdec5f9/m7ul-3.4.10-gcdec5f9.tar.gz` | 100.12 MiB | Linux `3.4.10` kernel source archive for **HTC One (`m7ul`)**, build `gcdec5f9`. |

---

## Nested `.git` History Packs (Removed Locally Before Push)
Two extracted BOINC snapshots contained embedded `.git` directories with a `132.52 MiB` packfile (`pack-8a36c5c3b737014eea09587b40984e2e0f16255a.pack`) pointing to `git://boinc.berkeley.edu/boinc-v2.git`:
- `hptg-1.0.755684/boinc-htc-open-140224/.git`
- `hptg-1.1.763718/boinc-htc-open-140224/.git`

Those nested `.git` directories were removed so the BOINC source files themselves could be tracked and pushed cleanly. The full upstream commit history is available at https://github.com/BOINC/boinc.
