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

import com.htc.ptg.R;
import com.htc.ptg.adapter.AttachProjectListAdapter;
import com.htc.ptg.client.IMonitor;
import com.htc.ptg.client.Monitor;
import com.htc.ptg.rpc.ProjectInfo;
import com.htc.ptg.utils.*;
import com.htc.sense.widget.HtcAlertDialog;
import com.htc.sense.widget.HtcEditText;
import com.htc.sense.widget.HtcListView;

import java.util.ArrayList;

import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.app.Service;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.ServiceConnection;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.IBinder;
import android.os.Parcelable;
import android.support.v4.app.NavUtils;
// delete by wangtao for remove v7.Lib
//import android.support.v7.app.ActionBar;
//import android.support.v7.app.ActionBarActivity;
// end delete 
import android.util.Log;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.Toast;
//delete ActionBarActivity by wangtao for v7.Lib
public class AttachProjectListActivity extends Activity/*ActionBarActivity*/{
	
	private static final int REQUEST_CODE_FIRST_TIME_SETUP = 0;

	private ListView lv;
	private AttachProjectListAdapter listAdapter;
	private Dialog manualUrlInputDialog;
	private Boolean acctMgrPresent = false;
	private IMonitor monitor = null;
	private boolean mIsBound = false;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {  
        super.onCreate(savedInstanceState);  
         
        if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectListActivity onCreate"); 
        
        doBindService();
		//get supported projects
		// try to get current client status from monitor
		//ClientStatus status;
// Move to background update
//		ArrayList<ProjectInfo> data = new ArrayList<ProjectInfo>();
//		try{
//			//status  = Monitor.getClientStatus();
//			acctMgrPresent = SplashActivity.monitor.getAcctMgrInfoPresent();
//			data = (ArrayList<ProjectInfo>) SplashActivity.monitor.getSupportedProjects();
//			if(Logging.DEBUG) Log.d( Logging.TAG,"monitor.getAndroidProjectsList returned with " + data.size() + " elements");
//		} catch (Exception e){
//			if(Logging.WARNING) Log.w(Logging.TAG,"AttachProjectListActivity: Could not load supported projects, clientStatus not initialized.");
//			finish();
//			return;
//		}
		
		// setup layout
        setContentView(R.layout.attach_project_list_layout);  
		lv = (HtcListView) findViewById(R.id.listview);
        listAdapter = new AttachProjectListAdapter(AttachProjectListActivity.this,R.id.listview,new ArrayList<ProjectInfo>());
        lv.setAdapter(listAdapter);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> arg0, View view, int position, long arg3) {
				onProjectClick(view);
			}
		});
        
        // setup action bar
		// add by wangtao for remove v7.Lib
        //ActionBar actionBar = getSupportActionBar();
		ActionBar actionBar = getActionBar();
		actionBar.setHomeButtonEnabled(true);
		// end add
        actionBar.setTitle(R.string.attachproject_list_header);
        
        // disable up as home if explicitly requested in intent (e.g. when navigating directly from splash screen)
        Intent i = getIntent();
        actionBar.setDisplayHomeAsUpEnabled(i.getBooleanExtra("showUp", true));
        
        
    }
    
	@Override
	protected void onDestroy() {
    	if(Logging.VERBOSE) Log.v(Logging.TAG, "AttachProjectListActivity onDestroy");
    	doUnbindService();
	    super.onDestroy();
	}	
	
	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
	    if(Logging.VERBOSE) Log.v(Logging.TAG, "AttachProjectListActivity onCreateOptionsMenu()");

	    MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.attach_list_menu, menu);

        // disable "add account manager" button, if account manager already present
        if(acctMgrPresent) {
        	MenuItem item = menu.findItem(R.id.acctmgr_add);
        	item.setVisible(false);
        }
        
		return true;
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
	    if(Logging.VERBOSE) Log.v(Logging.TAG, "AttachProjectListActivity onOptionsItemSelected()");

	    switch (item.getItemId()) {
	    	case R.id.acctmgr_add:
	    		startAttachProjectAcctMgrActivity();
	    		return true;
	    	case R.id.projects_add_url:
	    		showDialog(R.id.projects_add_url);
	    		return true;
	    	case android.R.id.home:
	    	    if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectListActivity onOptionsItemSelected(): navigate to logical parent");
	    		// navigate to logical parent (manifest) when home/up/appicon is clicked
	    	    NavUtils.navigateUpFromSameTask(this);
	            return true;
			default:
				return super.onOptionsItemSelected(item);
		}
	}
	
	// check whether device is online before starting connection attempt
	// as needed for AttachProjectLoginActivity (retrieval of ProjectConfig)
	// note: available internet does not imply connection to project server
	// is possible!
	private Boolean checkDeviceOnline() {
	    ConnectivityManager connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
	    NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
	    return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
	}
	
	// gets called by showDialog
	@Override
	protected Dialog onCreateDialog(int id) {
		LayoutInflater inflater = (LayoutInflater) this.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
		View customView = inflater.inflate(R.layout.attach_project_list_layout_manual_dialog, null);
		
		manualUrlInputDialog = new HtcAlertDialog.Builder(this)
		.setTitle(R.string.attachproject_list_manual_dialog_title)
		.setView(customView)
		.setPositiveButton(R.string.attachproject_list_manual_dialog_button, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				try {
					String url = ((HtcEditText) manualUrlInputDialog.findViewById(R.id.Input)).getText().toString();

					if(url == null) { // error while parsing
						showErrorToast(R.string.attachproject_list_manual_no_url);
					}
					else if(url.length()== 0) { //nothing in edittext
						showErrorToast(R.string.attachproject_list_manual_no_url);
					}
					else if(!checkDeviceOnline()) {
						showErrorToast(R.string.attachproject_list_no_internet);
					} else {
						manualUrlInputDialog.dismiss();
						startAttachProjectLoginActivity(null, url);
					}
				} catch (Exception e) {
					if(Logging.WARNING) Log.w(Logging.TAG,"error parsing edit text",e);
				}
			}
		})
		.create();
		
		return manualUrlInputDialog;
	}
	
	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data) {
		if (requestCode == REQUEST_CODE_FIRST_TIME_SETUP) {
			if(resultCode == RESULT_OK) {
				if (Logging.DEBUG) Log.d(Logging.TAG, "finish AttachProjectListActivity to complete first time setup");
				finish();
			}
		}
	}
	
	private void onProjectClick(View view) {
		if(!checkDeviceOnline()) {
			showErrorToast(R.string.attachproject_list_no_internet);
			return;
		}
		try {
			ProjectInfo project = (ProjectInfo) view.getTag();
			startAttachProjectLoginActivity(project, null); 
		} catch (Exception e) {
			if(Logging.WARNING) Log.w(Logging.TAG,"error parsing view tag",e);
			showErrorToast(R.string.attachproject_list_manual_no_url);
		}
	}
	
	private void startAttachProjectLoginActivity(ProjectInfo project, String url) {
		Intent intent = new Intent(this, AttachProjectLoginActivity.class);
		intent.putExtra("projectInfo", (Parcelable)project);
		intent.putExtra("url", url);
		
		boolean isFirstTimeSetup = getIntent().getBooleanExtra("firstTimeSetup", false);
		if (isFirstTimeSetup) {
			intent.putExtra("firstTimeSetup", true);
			startActivityForResult(intent, REQUEST_CODE_FIRST_TIME_SETUP);
		} else {
			startActivity(intent);
		}
	}
	
	private void startAttachProjectAcctMgrActivity() {
		Intent intent = new Intent(this, AttachProjectAcctMgrActivity.class);
		
		boolean isFirstTimeSetup = getIntent().getBooleanExtra("firstTimeSetup", false);
		if (isFirstTimeSetup) {
			intent.putExtra("firstTimeSetup", true);
			startActivityForResult(intent, REQUEST_CODE_FIRST_TIME_SETUP);
		} else {
			startActivity(intent);
		}
	}

	private void showErrorToast(int resourceId) {
		Toast toast = Toast.makeText(getApplicationContext(), resourceId, Toast.LENGTH_SHORT);
		toast.show();
	}
	
	private ServiceConnection mConnection = new ServiceConnection() {
	    public void onServiceConnected(ComponentName className, IBinder service) {
	        // This is called when the connection with the service has been established, getService returns 
	    	// the Monitor object that is needed to call functions.
	        monitor = IMonitor.Stub.asInterface(service);
		    mIsBound = true;
		    
			UpdateProjectListAsyncTask task = new UpdateProjectListAsyncTask();
			task.execute();
	    }

	    public void onServiceDisconnected(ComponentName className) {
	    	// This should not happen
	        monitor = null;
		    mIsBound = false;
	    }
	};
	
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
	
	private class UpdateProjectListAsyncTask extends AsyncTask<Void, Void, ArrayList<ProjectInfo>> {

		@Override
		protected ArrayList<ProjectInfo> doInBackground(Void... arg0) {
			
			if (!mIsBound) return null;
			ArrayList<ProjectInfo> data = new ArrayList<ProjectInfo>();
			try{
				//status  = Monitor.getClientStatus();
				acctMgrPresent = monitor.getAcctMgrInfoPresent();
				data = (ArrayList<ProjectInfo>) monitor.getSupportedProjects();
				if(Logging.DEBUG) Log.d( Logging.TAG,"monitor.getAndroidProjectsList returned with " + data.size() + " elements");
			} catch (Exception e){
				if(Logging.WARNING) Log.w(Logging.TAG,"AttachProjectListActivity: Could not load supported projects, clientStatus not initialized.");
				finish();
			}
			return data;
		}
		
		protected void onPostExecute(ArrayList<ProjectInfo> result) {
	        if (listAdapter!=null && result!=null) {
	        	listAdapter.addAll(result);
	        }
	    }
	}

}
