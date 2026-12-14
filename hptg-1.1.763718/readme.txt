How To Build HTC Power To Give Android Application

Download:
=========
1. Download Android SDK. (http://developer.android.com/sdk/index.html)
2. Install Android 4.22 (API 17) and 4.3 (API 18) SDK Platforms in Android SDK Manager.
3. Download Apache Ant (http://ant.apache.org/bindownload.cgi)

Build the App:
============
set the following environment variables:
export ANT_HOME=[where you installed the Apache Ant]
export PATH=$ANT_HOME/bin:$PATH
export ANDROID_HOME = [where you installed the Android SDK]

Run the following command from [htc-power-to-give\1.1\mainline] directory
ant clean debug

Output Binary Files:
================
After the build process is finished, there should be a file named "SplashActivity-debug.apk" found in the bin folder.

================================================================================================
How to Build BOINC client which embeds in HTC Power To Give

Download:
=========
The full source is aviable in boinc-htc-open.zip

Build the client:
=============
Please refer to http://boinc.berkeley.edu/trac/wiki/AndroidBuildClient
