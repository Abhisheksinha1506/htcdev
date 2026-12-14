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

import java.util.ArrayList;

import com.htc.htcjavaflag.HtcBuildFlag;
import com.htc.ptg.R;
import com.htc.ptg.adapter.*;
import com.htc.ptg.adapter.NavDrawerListAdapter.NavDrawerItem;
import com.htc.ptg.client.*;
import com.htc.ptg.utils.*;
import com.htc.ptg.rpc.Project;
import com.htc.sense.widget.HtcAlertDialog;
import com.htc.sense.widget.HtcListView;

import android.app.Activity;
import android.app.ActionBar;
import android.app.Service;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.pm.PackageManager.NameNotFoundException;
import android.content.res.Configuration;
import android.net.Uri;
import android.os.AsyncTask;
import android.os.Bundle; 
import android.os.IBinder;
import android.os.RemoteException;
import android.util.Log;  
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;
import android.support.v4.app.ActionBarDrawerToggle;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentTransaction;
import android.support.v4.view.GravityCompat;
import android.support.v4.widget.DrawerLayout;
// delete by wangtao for remove v7.Lib
//import android.support.v7.app.*;
// end delete

//delete ActionBarActivity by wangtao for remove v7.Lib
public class BOINCActivity extends FragmentActivity /*ActionBarActivity*/ {
	
	public static IMonitor monitor;
	private Integer clientComputingStatus = -1;
	private Integer numberProjectsInNavList = 0;
	static Boolean mIsBound = false;
	
	// app title (changes with nav bar selection)
	private CharSequence mTitle;
	// nav drawer title
	private CharSequence mDrawerTitle;
	
	private DrawerLayout mDrawerLayout;
	private HtcListView mDrawerList;
	private ActionBarDrawerToggle mDrawerToggle;
	private NavDrawerListAdapter mDrawerListAdapter;
	private EventLogger mEventLogger;
	
	// --- HTC ---
	private int mLastFragmentId = -1;
	private int mCurrentFragmentId = -1;

	private ServiceConnection mConnection = new ServiceConnection() {
	    public void onServiceConnected(ComponentName className, IBinder service) {
	        // This is called when the connection with the service has been established, getService returns 
	    	// the Monitor object that is needed to call functions.
	        monitor = IMonitor.Stub.asInterface(service);
		    mIsBound = true;
		    determineStatus();
	    }

	    public void onServiceDisconnected(ComponentName className) {
	    	// This should not happen
	        monitor = null;
		    mIsBound = false;
	    }
	};
	
	private BroadcastReceiver mClientStatusChangeRec = new BroadcastReceiver() {
		@Override
		public void onReceive(Context context,Intent intent) {
			if(Logging.VERBOSE) Log.d(Logging.TAG, "BOINCActivity ClientStatusChange - onReceive()"); 
			determineStatus();
		}
	};
	private IntentFilter ifcsc = new IntentFilter("com.htc.ptg.clientstatuschange");
	
    @Override
    public void onCreate(Bundle savedInstanceState) {  
        if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity onCreate()"); 
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main); 

        // setup navigation bar
        mTitle = mDrawerTitle = getTitle();
        mDrawerLayout = (DrawerLayout) findViewById(R.id.drawer_layout);
        mDrawerLayout.setDrawerShadow(R.drawable.drawer_shadow, GravityCompat.START);
        
		mDrawerList = (HtcListView) findViewById(R.id.list_slidermenu);
		mDrawerList.setOnItemClickListener(new ListView.OnItemClickListener(){
			@Override
			public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
				NavDrawerItem item = mDrawerListAdapter.getItem(position);
				if (isFragment(item) && item.getId() == mCurrentFragmentId) { // no effect when selecting the same fragment
					mDrawerLayout.closeDrawers();
				} else {
					// display view for selected nav drawer item
					dispatchNavBarOnClick(item, false);
				}
			}});
		mDrawerListAdapter = new NavDrawerListAdapter(getApplicationContext());
		mDrawerList.setAdapter(mDrawerListAdapter);
		// enabling action bar app icon and behaving it as toggle button
		
		// delete by wangtao for remove v7.Lib
		//getSupportActionBar().setDisplayHomeAsUpEnabled(true);
		//getSupportActionBar().setHomeButtonEnabled(true);
		// end delete
		
		// add by wangtao for remove v7.Lib
		getActionBar().setDisplayHomeAsUpEnabled(true);
		getActionBar().setHomeButtonEnabled(true);
		// end add

		mDrawerToggle = new ActionBarDrawerToggle(this, mDrawerLayout,
				R.drawable.ic_drawer, //nav menu toggle icon
				R.string.app_name, // nav drawer open - description for accessibility
				R.string.app_name // nav drawer close - description for accessibility
		) {
			public void onDrawerClosed(View view) {

				// add by wangtao for remove v7.Lib
				//getSupportActionBar().setTitle(mTitle);
				getActionBar().setTitle(mTitle);
				// end add
				
				// calling onPrepareOptionsMenu() to show action bar icons
				// add by wangtao for remove v7.Lib
				//supportInvalidateOptionsMenu();
				invalidateOptionsMenu();
				// end add
				
			}

			public void onDrawerOpened(View drawerView) {
				
				// add by wangtao for remove v7.Lib
				//getSupportActionBar().setTitle(mDrawerTitle);
				getActionBar().setTitle(mDrawerTitle);
				//end add
				mDrawerListAdapter.notifyDataSetChanged(); // force redraw of all items (adapter.getView()) in order to adapt changing icons or number of tasks/notices
				// calling onPrepareOptionsMenu() to hide action bar icons
				// add by wangtao for remove v7.Lib
				//supportInvalidateOptionsMenu();
				invalidateOptionsMenu();
				// end add
			}
		};
		mDrawerLayout.setDrawerListener(mDrawerToggle);


		// try to restore previous state
		if (savedInstanceState == null) {
			// on first time display view
			dispatchNavBarOnClick(mDrawerListAdapter.getItem(NavDrawerListAdapter.TASKS_INDEX), true);
		} else {
			int selectedId = savedInstanceState.getInt("navBarSelectionId");
			NavDrawerItem item = mDrawerListAdapter.getItemForId(selectedId);
			if(item == null) dispatchNavBarOnClick(mDrawerListAdapter.getItem(NavDrawerListAdapter.TASKS_INDEX), true);
			else dispatchNavBarOnClick(item,true);
			if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity.onCreate pre selected nav bar item with id: " + selectedId);
		}

        //bind monitor service
        doBindService();
    }
    
	@Override
	protected void onSaveInstanceState(Bundle outState) {
		outState.putInt("navBarSelectionId", mDrawerListAdapter.selectedMenuId);
		super.onSaveInstanceState(outState);
	}

	@Override
	protected void onDestroy() {
    	if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity onDestroy()");
	    doUnbindService();
	    super.onDestroy();
	}

	@Override
	protected void onResume() { // gets called by system every time activity comes to front. after onCreate upon first creation
    	if(Logging.VERBOSE) Log.d(Logging.TAG, "BOINCActivity onResume()");
	    super.onResume();
	    registerReceiver(mClientStatusChangeRec, ifcsc, PermissionDefs.SEND_BROADCAST, null);
	    determineStatus();
	}
	
	// --- HTC ---
	@Override
	protected void onPostResume() {
		if(Logging.VERBOSE) Log.d(Logging.TAG, "BOINCActivity onPostResume()");
		super.onPostResume();
		
		// navigate to explicitly requested fragment (e.g. after project attach)
		Intent i = getIntent();
		int id = i.getIntExtra("targetFragment", -1);
		if(id > -1) {
			dispatchNavBarOnClick(mDrawerListAdapter.getItemForId(id),false);
			
			// clear extra value since the navigation to requested fragment is needed only once
			i.putExtra("targetFragment", -1);
			setIntent(i);
		}
	}
	
	// --- HTC ---
	@Override
	protected void onNewIntent(Intent intent) {
		if(Logging.VERBOSE) Log.d(Logging.TAG, "BOINCActivity onNewIntent()");
		setIntent(intent);
	}

	@Override
	protected void onPause() { // gets called by system every time activity loses focus.
    	if(Logging.VERBOSE) Log.v(Logging.TAG, "BOINCActivity onPause()");
	    super.onPause();
	    unregisterReceiver(mClientStatusChangeRec);
	    
	    // Dump Event Logs to HTC logs
	    if (HtcBuildFlag.Htc_DEBUG_flag) {
	    	if (mEventLogger == null) mEventLogger = new EventLogger();
	    	mEventLogger.DumpEventLogs(monitor);
	    }
	}
	
	@Override
	public void onBackPressed() {
		if (mCurrentFragmentId == R.string.tab_preferences) {
			NavDrawerItem item = mDrawerListAdapter.getItemForId(mLastFragmentId);
			if (item != null) {
				dispatchNavBarOnClick(item, false);
				mLastFragmentId = -1;
				return;
			}
		}
		super.onBackPressed();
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
	/*
	public IMonitor getMonitorService() {
		if(!mIsBound) if(Logging.WARNING) Log.w(Logging.TAG, "Fragment trying to obtain serive reference, but Monitor not bound in BOINCActivity");
		return monitor;
	}*/
	
	public void startAttachProjectListActivity() {
		if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity attempt to start ");
		startActivity(new Intent(this,AttachProjectListActivity.class));
	}
	
	/**
	 * React to selection of nav bar item
	 * @param item
	 * @param position
	 * @param init
	 */
	private void dispatchNavBarOnClick(NavDrawerItem item, boolean init) {
		// update the main content by replacing fragments
		FragmentTransaction ft = getSupportFragmentManager().beginTransaction();
		Boolean fragmentChanges = false;
		if(init) {
			// if init, setup status fragment
			ft.replace(R.id.status_container, new StatusFragment());
		}
		if(!item.isProjectItem()) {
			switch (item.getId()) {
			case R.string.welcome_title:
				ft.replace(R.id.frame_container, new WelcomeFragment());
				fragmentChanges = true;
				break;
			case R.string.tab_tasks:
				ft.replace(R.id.frame_container, new TasksFragment());
				fragmentChanges = true;
				break;
			case R.string.tab_notices:
				ft.replace(R.id.frame_container, new NoticesFragment());
				fragmentChanges = true;
				break;
			case R.string.tab_projects:
				ft.replace(R.id.frame_container, new ProjectsFragment());
				fragmentChanges = true;
				break;
	    	case R.string.menu_help:
	    		Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("http://www.htc.com/ptg/faq"));
	    		startActivity(i);
	    		break;
	    	case R.string.menu_about:
	    		LayoutInflater inflater = LayoutInflater.from(this);
	    		View v = inflater.inflate(R.layout.dialog_about, null);
	    		
				TextView tvVersion = (TextView)v.findViewById(R.id.version);
				try {
					String full_version = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
					String disp_version = full_version;
					String[] nums = full_version.split("\\.");
					if (nums != null && nums.length > 2)
						disp_version = nums[0] + "." + nums[1] + "." + nums[2]; 
		
					tvVersion.setText(getString(R.string.about_version) + " " + disp_version);
				} catch (NameNotFoundException e) {
					if(Logging.WARNING) Log.w(Logging.TAG, "version name not found.");
				}
    			    		
				HtcAlertDialog dialog = new HtcAlertDialog.Builder(this)
				.setTitle(R.string.menu_about)
				.setView(v)
				.setPositiveButton(R.string.about_button,
						new DialogInterface.OnClickListener() {
							public void onClick(DialogInterface dialog, int whichButton) {
								dialog.dismiss();
							}
						})
				.create();
				dialog.show();
	    		break;
			case R.string.menu_exit:
				if(Logging.DEBUG) Log.d(Logging.TAG,"exit BOINC");
				new QuitClientAsync().execute();
				Intent exitSplash = new Intent(this,SplashActivity.class);
				exitSplash.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
				startActivity(exitSplash);
				break;
			case R.string.menu_eventlog:
				startActivity(new Intent(this,EventLogActivity.class));
				break;
			case R.string.projects_add:
				startActivity(new Intent(this, AttachProjectListActivity.class));
				break;
			case R.string.tab_preferences:
				ft.replace(R.id.frame_container, new PrefsFragment());
				fragmentChanges = true;
				break;
	
			default:
				if(Logging.ERROR) Log.d(Logging.TAG, "dispatchNavBarOnClick() could not find corresponding fragment for " + item.getTitle());
				break;
			}

		} else {
			// ProjectDetailsFragment. Data shown based on given master URL
			Bundle args = new Bundle();
			args.putString("url", item.getProjectMasterUrl());
			Fragment frag = new ProjectDetailsFragment();
			frag.setArguments(args);
			ft.replace(R.id.frame_container, frag);
			fragmentChanges = true;
		}

		mDrawerLayout.closeDrawer(mDrawerList);
		
		if(fragmentChanges) {
			ft.commit();
			setTitle(item.getTitle());
			mDrawerListAdapter.selectedMenuId = item.getId(); //highlight item persistently
			mDrawerListAdapter.notifyDataSetChanged(); // force redraw
			
			mLastFragmentId = mCurrentFragmentId;
			mCurrentFragmentId = item.getId();
		}

		if(Logging.DEBUG) Log.d(Logging.TAG, "displayFragmentForNavDrawer() " + item.getTitle());
	}
	
	private boolean isFragment(NavDrawerItem item) {
		switch (item.getId()) {
		case R.string.menu_help:
		case R.string.menu_about:
		case R.string.menu_exit:
		case R.string.menu_eventlog:
		case R.string.projects_add:
			return false;

		default:
			return true;
		}
	}
    
    // tests whether status is available and whether it changed since the last event.
	private void determineStatus() {
    	try {
			if(mIsBound) { 
				Integer newComputingStatus = monitor.getComputingStatus();
				if(newComputingStatus != clientComputingStatus) {
					// computing status has changed, update and invalidate to force adaption of action items
					clientComputingStatus = newComputingStatus;
					// add by wangtao for remove v7.Lib
					//supportInvalidateOptionsMenu();
					invalidateOptionsMenu();
					// end add
				}
				if(numberProjectsInNavList != monitor.getProjects().size())
					numberProjectsInNavList = mDrawerListAdapter.compareAndAddProjects((ArrayList<Project>)monitor.getProjects());
				//setAppTitle();
			} 
    	} catch (Exception e) {}
    }
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
	    if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity onCreateOptionsMenu()");

	    MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.main_menu, menu);
		return true;
	}

	@Override
	public boolean onPrepareOptionsMenu(Menu menu) {
	    if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity onPrepareOptionsMenu()");
		
		// run mode, set title and icon based on status
		MenuItem runMode = menu.findItem(R.id.run_mode);
		if(clientComputingStatus == ClientStatus.COMPUTING_STATUS_NEVER) {
			// display play button
			runMode.setTitle(R.string.menu_run_mode_enable);
			runMode.setIcon(R.drawable.icon_btn_play_dark);
		} else {
			// display stop button
			runMode.setTitle(R.string.menu_run_mode_disable);
			runMode.setIcon(R.drawable.icon_btn_pause_dark);
		}
		
		return super.onPrepareOptionsMenu(menu);
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
	    if(Logging.DEBUG) Log.d(Logging.TAG, "BOINCActivity onOptionsItemSelected()");

	    // toggle drawer
	    if (mDrawerToggle.onOptionsItemSelected(item)) {
			return true;
		}
	    
	    switch (item.getItemId()) {
			case R.id.run_mode:
				if(item.getTitle().equals(getApplication().getString(R.string.menu_run_mode_disable))) {
					if(Logging.DEBUG) Log.d(Logging.TAG,"run mode: disable");
					new WriteClientModeAsync().execute(BOINCDefs.RUN_MODE_NEVER);
				} else if (item.getTitle().equals(getApplication().getString(R.string.menu_run_mode_enable))) {
					if(Logging.DEBUG) Log.d(Logging.TAG,"run mode: enable");
					new WriteClientModeAsync().execute(BOINCDefs.RUN_MODE_AUTO);
				} else if(Logging.DEBUG) Log.d(Logging.TAG,"run mode: unrecognized command");
				return true;
			case R.id.projects_add:
				startActivity(new Intent(this, AttachProjectListActivity.class));
				return true;
			default:
				return super.onOptionsItemSelected(item);
		}
	}

	@Override
	protected void onPostCreate(Bundle savedInstanceState) {
		super.onPostCreate(savedInstanceState);
		// Sync the toggle state after onRestoreInstanceState has occurred.
		mDrawerToggle.syncState();
	}

	@Override
	public void onConfigurationChanged(Configuration newConfig) {
		super.onConfigurationChanged(newConfig);
		// Pass any configuration change to the drawer toggls
		mDrawerToggle.onConfigurationChanged(newConfig);
	}

	@Override
	public void setTitle(CharSequence title) {
		mTitle = title;
		//add by wangtao for remove v7.Lib
        //getSupportActionBar().setTitle(mTitle);
		getActionBar().setTitle(mTitle);
		// end add
	}

	// monitor.quitClient is blocking (Thread.sleep)
	// execute in AsyncTask to maintain UI responsiveness
	private final class QuitClientAsync extends AsyncTask<Void, Void, Void> {

		@Override
		protected Void doInBackground(Void... params) {
			try {
				monitor.quitClient();
			} catch (RemoteException e) {}
			return null;
		}
	}
	
	private final class WriteClientModeAsync extends AsyncTask<Integer, Void, Boolean> {
		
		@Override
		protected Boolean doInBackground(Integer... params) {
			// setting provided mode for both, CPU computation and network.
			Boolean runMode;
			try {
				runMode = monitor.setRunMode(params[0]);
			} catch (RemoteException e) {
				runMode = false;
			}
			Boolean networkMode;
			try {
				networkMode = monitor.setNetworkMode(params[0]);
			} catch (RemoteException e) {
				networkMode = false;
			}
			return runMode && networkMode;
		}
		
		@Override
		protected void onPostExecute(Boolean success) {
			if(success)
				try {
					monitor.forceRefresh();
				} catch (RemoteException e) {}
			else if(Logging.WARNING) Log.w(Logging.TAG,"setting run and network mode failed");
		}
	}
}
