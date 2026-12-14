/********************************************************************************
 (C) 2014 HTC Corporation. All rights reserved.  
 HTC Power To Give is created by HTC Corporation, based upon BOINC, which is 
 copyright (C) 2003-2014 University of California and distributed under the 
 Lesser General Public License ("LGPL"), whose terms apply to use of this source code.
 ******************************************************************************/

package com.htc.ptg;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import com.htc.htcjavaflag.HtcBuildFlag;
import com.htc.ptg.utils.Logging;

import android.app.ActivityManager;
import android.app.ActivityManager.MemoryInfo;
import android.app.Application;
import android.content.SharedPreferences;
import android.util.Log;

public class MainApp extends Application {

	SharedPreferences mPrefs;
	long mTotalMemory = -1;
	long mCPUMaxFrequency = -1;
	int mNumberOfCPU = -1;

	@Override
	public void onCreate() {
		// TODO Auto-generated method stub
		super.onCreate();
		
		mPrefs = this.getApplicationContext().getSharedPreferences("myAppPrefs", 0);
		
		if (HtcBuildFlag.Htc_DEBUG_flag)
			Logging.setLogLevel(5);
		else
			Logging.setLogLevel(3);
	}
	
	public boolean isGlobalPrefsInited() {
		return mPrefs.getBoolean("GlobalPrefsInited", false);
	}

	public void setGlobalPrefsInited() {
		SharedPreferences.Editor edit = mPrefs.edit();
		edit.putBoolean("GlobalPrefsInited", true);
		edit.commit();
	}
	
	public boolean isTermsOfUseAgreed() {
		return mPrefs.getBoolean("TermsOfUseAgreed", false);
	}
	
	public void setTermsOfUseAgreed() {
		SharedPreferences.Editor edit = mPrefs.edit();
		edit.putBoolean("TermsOfUseAgreed", true);
		edit.commit();
	}
	
	public boolean isWelcomeShown() {
		return mPrefs.getBoolean("WelcomeShown", false);
	}
	
	public void setWelcomeShown() {
		SharedPreferences.Editor edit = mPrefs.edit();
		edit.putBoolean("WelcomeShown", true);
		edit.commit();
	}
	
	public boolean isProjectHTTPSSupported(String projectUrl) {
		return mPrefs.getBoolean(projectUrl, false);
	}
	
	public void setProjectHTTPSSupported(String projectUrl) {
		SharedPreferences.Editor edit = mPrefs.edit();
		edit.putBoolean(projectUrl, true);
		edit.commit();
	}
	
	public boolean hasMemoryAbove1G() {
		return getTotalMemory() > 1000000000; // above 1g memory
	}
 
	private long getTotalMemory() {
		if (mTotalMemory < 0) {
			try {
				ActivityManager activityManager = (ActivityManager) getSystemService(ACTIVITY_SERVICE);
				MemoryInfo memoryInfo = new MemoryInfo();
				activityManager.getMemoryInfo(memoryInfo);
				mTotalMemory = memoryInfo.totalMem;
			} 
			catch (Exception e) {
				Log.e(Logging.TAG, "fail to get total memory", e);
				mTotalMemory = -1;
			}
		}
		return mTotalMemory;
	}
	
	public long getCPUMaxFrequency() {
		if (mCPUMaxFrequency < 0) {
             try {
            	 String[] args = {
            			 "/system/bin/cat",
            			 "/sys/devices/system/cpu/cpu0/cpufreq/cpuinfo_max_freq" };
            	 InputStream inputStream = new ProcessBuilder(args).start().getInputStream();
            	 BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream));
            	 String result = reader.readLine();
            	 reader.close();
            	 
            	 mCPUMaxFrequency = Integer.valueOf(result) * 1024; // convert from KHZ to HZ 
             } catch (IOException e) {
            	 Log.e(Logging.TAG, "fail to get cpu max frequency", e);
            	 mCPUMaxFrequency = -1;
             }
		}
		return mCPUMaxFrequency;
	}
	
	public int getNumberOfCPU() {
		if (mNumberOfCPU < 0) {
			try {
				mNumberOfCPU = Runtime.getRuntime().availableProcessors();
			} catch(Exception e) {
				Log.e(Logging.TAG, "fail to get number of cpu cores", e);
				mNumberOfCPU = 1;
			}
		}
		return mNumberOfCPU;
	}
}
