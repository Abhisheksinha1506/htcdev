/********************************************************************************
 (C) 2014 HTC Corporation. All rights reserved.  
 HTC Power To Give is created by HTC Corporation, based upon BOINC, which is 
 copyright (C) 2003-2014 University of California and distributed under the 
 Lesser General Public License ("LGPL"), whose terms apply to use of this source code.
 ******************************************************************************/

/*******************************************************************************
 * This file is part of BOINC.
 * http://boinc.berkeley.edu
 * Copyright (C) 2012 University of California
 * 
 * BOINC is free software; you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License
 * as published by the Free Software Foundation,
 * either version 3 of the License, or (at your option) any later version.
 * 
 * BOINC is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.
 * See the GNU Lesser General Public License for more details.
 * 
 * You should have received a copy of the GNU Lesser General Public License
 * along with BOINC.  If not, see <http://www.gnu.org/licenses/>.
 ******************************************************************************/
package com.htc.ptg;

import java.util.Map;

import com.google.analytics.tracking.android.EasyTracker;
import com.google.analytics.tracking.android.Fields;
import com.google.analytics.tracking.android.GoogleAnalytics;
import com.google.analytics.tracking.android.MapBuilder;
import com.google.analytics.tracking.android.Tracker;
import com.htc.ptg.R;
import com.htc.ptg.client.ClientStatus;
import com.htc.ptg.client.IMonitor;
import com.htc.ptg.client.Monitor;
import com.htc.ptg.utils.Logging;
import com.htc.ptg.utils.PermissionDefs;
import android.app.Activity;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager.NameNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.view.View.OnLongClickListener;
import android.widget.ImageView;

/**
 * Activity shown at start. Forwards to BOINCActivity automatically, once Monitor has connected to Client and received first data via RPCs.
 * This Activity can not be navigated to, it is also not part of the history stack.
 * Is also shown during shutdown.
 * Long click on the BOINC logo brings up the EventLog, in case their is a problem with the RPC connection that needs to be debugged.
 * @author Joachim Fritzsch
 *
 */
public class SplashActivity extends Activity {
	
	private static final int REQUEST_SHOW_WELCOME = 0;
	private static final int REQUEST_SHOW_TERMS_OF_USE = 1;
	
	private Boolean mIsBound = false;
	private MainApp application;
	private Activity activity = this;
	private static IMonitor monitor = null;
	private int mSetupStatus = -1;
	private boolean mIsWaitingWelcomeResult = false;
	private boolean mIsWaitingTermsOfUseResult = false;

	// --- HTC Campaign ---
	private static final String GA_PROPERTY_ID = "UA-48831011-1";
	private static final String SCREEN_LABEL = "Home Screen";
	
	// This examples assumes the use of Google Analytics campaign
	// "utm" parameters, like "utm_source"
	private static final String CAMPAIGN_SOURCE_PARAM = "utm_source";
	Tracker mTracker;
	// --- HTC Campaign ---
	
	private ServiceConnection mConnection = new ServiceConnection() {
	    public void onServiceConnected(ComponentName className, IBinder service) {
	        // This is called when the connection with the service has been established
		    mIsBound = true;
		    monitor = IMonitor.Stub.asInterface(service);
	    }

	    public void onServiceDisconnected(ComponentName className) {
	    	// This should not happen
		    mIsBound = false;
		    monitor = null;
	    }
	};
	
	private BroadcastReceiver mClientStatusChangeRec = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context,Intent intent) {
			if(mIsBound) {
				try {
					mSetupStatus = SplashActivity.monitor.getSetupStatus();
					proceedSetup();
				} catch(Exception e) {}
			}
		}
	};
	private IntentFilter ifcsc = new IntentFilter("com.htc.ptg.clientstatuschange");

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity onCreate()");
		
		application = (MainApp)getApplication();
		
		super.onCreate(savedInstanceState);
		
		// --- HTC Campaign ---
	    mTracker = GoogleAnalytics.getInstance(this).getTracker(GA_PROPERTY_ID);
		// --- HTC Campaign ---
	    
	    // --- Log Version ---
		try {
			String full_version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
			Log.d(Logging.TAG, "PowerToGive version: " + full_version);
		} catch (NameNotFoundException e) {
			if(Logging.WARNING) Log.w(Logging.TAG, "version name not found.");
		}
	    // -------------------
	    
		setContentView(R.layout.splash_layout);
		
		doBindService();
		setupView();
	}
	
	@Override
	protected void onResume() { // gets called by system every time activity comes to front. after onCreate upon first creation
    	if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity onResume()");
	    super.onResume();
		registerReceiver(mClientStatusChangeRec, ifcsc, PermissionDefs.SEND_BROADCAST, null);
	}

	@Override
	protected void onPause() { // gets called by system every time activity loses focus.
    	if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity onPause()");
	    super.onPause();
	    unregisterReceiver(mClientStatusChangeRec);
	}
	
	@Override
	protected void onDestroy() {
    	if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity onDestroy()");
	    super.onDestroy();
	    doUnbindService();
	}
	
	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data) {
		if (requestCode == REQUEST_SHOW_WELCOME) {
			mIsWaitingWelcomeResult = false;
			if (resultCode == RESULT_OK) {
				((MainApp)getApplication()).setWelcomeShown();
				proceedSetup();
			} else {
				finish();
			}
		} else if (requestCode == REQUEST_SHOW_TERMS_OF_USE) {
			mIsWaitingTermsOfUseResult = false;
			if (resultCode == RESULT_OK) {
				((MainApp) getApplication()).setTermsOfUseAgreed();
				proceedSetup();
			} else{
				finish();
			}
		}
	}
	
	private void doBindService() {
		// start service to allow setForeground later on...
		startService(new Intent(this, Monitor.class));
	    // Establish a connection with the service, onServiceConnected gets called when
		bindService(new Intent(this, Monitor.class), mConnection, Service.BIND_AUTO_CREATE);
	}
	
	private void doUnbindService() {
	    if (mIsBound) {
	        // Detach existing connection.
	        unbindService(mConnection);
	        mIsBound = false;
	    }
	}
	
	private void setupView() {
		// set long click listener to go to eventlog
		ImageView imageView = (ImageView) findViewById(R.id.logo);
		imageView.setOnLongClickListener(new OnLongClickListener() {
			@Override
			public boolean onLongClick(View v) {
				startActivity(new Intent(activity, EventLogActivity.class));
				finish();
				return true;
			}
		});
	}
	
	private void proceedSetup() {
		switch (mSetupStatus) {
		case ClientStatus.SETUP_STATUS_AVAILABLE:
			if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity SETUP_STATUS_AVAILABLE");
			if (!application.isWelcomeShown()) {
				showWelcome();
			} else if (!application.isTermsOfUseAgreed()) {
				showTermsOfUse();
			} else {
				// forward to BOINCActivity
				goToMainActivity();
			}
			break;
			
		case ClientStatus.SETUP_STATUS_CLOSED:
			if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity SETUP_STATUS_CLOSED"); 
			// close this activity
			finish();
			break;
			
		case ClientStatus.SETUP_STATUS_NOPROJECT:
			if(Logging.DEBUG) Log.d(Logging.TAG, "SplashActivity SETUP_STATUS_NOPROJECT");
			if (!application.isWelcomeShown()) {
				showWelcome();
			} else if (!application.isTermsOfUseAgreed()) {
				showTermsOfUse();
			} else {
				// forward to PROJECTATTACH
				goToAttachProjectActivity();
			}
			break;
			
		case ClientStatus.SETUP_STATUS_ERROR:
			if(Logging.ERROR) Log.e(Logging.TAG, "SplashActivity SETUP_STATUS_ERROR"); 
			// do not show log here. error is just a notification of timeout, which is followed by an intermediate (and indefinate) retry
			break;
		}
	}
	
	private void showWelcome() {
		if (!mIsWaitingWelcomeResult) {
			startActivityForResult(new Intent(activity, WelcomeActivity.class), REQUEST_SHOW_WELCOME);
			mIsWaitingWelcomeResult = true;
		}
	}
	
	private void showTermsOfUse() {
		if (!mIsWaitingTermsOfUseResult) {
			startActivityForResult(new Intent(activity, TermsOfUseActivity.class), REQUEST_SHOW_TERMS_OF_USE);
			mIsWaitingTermsOfUseResult = true;
		}
	}
	
	private void goToMainActivity() {
		Intent startMain = new Intent(activity,BOINCActivity.class);
		startMain.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP); 
		startMain.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
		startActivity(startMain);
		finish();
	}
	
	private void goToAttachProjectActivity() {
		Intent startAttach = new Intent(activity, AttachProjectListActivity.class);
		startAttach.putExtra("showUp", false);
		startAttach.putExtra("firstTimeSetup", true);
		startActivity(startAttach);
		finish();
	}

	@Override
	protected void onStart() {
		super.onStart();
		
		// --- HTC Campaign ---
	    // Set screen name on tracker so that all subsequent hits will use this value.
	    mTracker.set(Fields.SCREEN_NAME, SCREEN_LABEL);

	    // Get the intent that started this Activity.
	    Intent intent = this.getIntent();
	    Uri uri = intent.getData();

		// Send a screen view using any available campaign or referrer data.
	    MapBuilder.createAppView().setAll(getReferrerMapFromUri(uri));
		
		EasyTracker.getInstance(this).activityStart(this);
		// --- HTC Campaign ---
	}

	@Override
	protected void onStop() {
		super.onStop();
		
		// --- HTC Campaign ---
		EasyTracker.getInstance(this).activityStop(this);
		// --- HTC Campaign ---
	}
	
	/*
	 * Given a URI, returns a map of campaign data that can be sent with
	 * any GA hit.
	 *
	 * @param uri A hierarchical URI that may or may not have campaign data
	 *     stored in query parameters.
	 *
	 * @return A map that may contain campaign or referrer
	 *     that may be sent with any Google Analytics hit.
	 */
	Map<String,String> getReferrerMapFromUri(Uri uri) {
		
		MapBuilder paramMap = new MapBuilder();
		
		// If no URI, return an empty Map.
		if (uri == null) { return paramMap.build(); }
		
		// Source is the only required campaign field. No need to continue if not present.
		if (uri.getQueryParameter(CAMPAIGN_SOURCE_PARAM) != null) {
			// MapBuilder.setCampaignParamsFromUrl parses Google Analytics campaign
			// ("UTM") parameters from a string URL into a Map that can be set on
			// the Tracker.

			paramMap.setCampaignParamsFromUrl(uri.toString());
		} else if (uri.getAuthority() != null) {
			// If no source parameter, set authority to source and medium to "referral".
			paramMap.set(Fields.CAMPAIGN_MEDIUM, "referral");
			paramMap.set(Fields.CAMPAIGN_SOURCE, uri.getAuthority());
		}
		
		return paramMap.build();
	}
}
