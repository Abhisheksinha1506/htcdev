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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;

import android.app.ActionBar;
import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.IBinder;
import android.support.v4.app.FragmentActivity;
import android.support.v4.app.FragmentManager;
// delete by wangtao for remove v7.Lib
//import android.support.v7.app.ActionBar;
//import android.support.v7.app.ActionBar.Tab;
//import android.support.v7.app.ActionBarActivity;
// end delete
import android.text.ClipboardManager;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ListView;
import android.widget.Toast;

import com.htc.ptg.R;
import com.htc.ptg.adapter.ClientLogListAdapter;
import com.htc.ptg.client.IMonitor;
import com.htc.ptg.client.Monitor;
import com.htc.ptg.rpc.Message;
import com.htc.ptg.utils.BOINCUtils;
import com.htc.ptg.utils.Logging;

//delete ActionBarActivity by wangtao for remove v7.Lib
public class EventLogActivity extends FragmentActivity/*ActionBarActivity*/ {
	
	private IMonitor monitor;
	private Boolean mIsBound = false;

	public EventLogClientFragment clientFrag;
	public ListView clientLogList;
	public ClientLogListAdapter clientLogListAdapter;
	public ArrayList<Message> clientLogData = new ArrayList<Message>();

	private ArrayList<EventLogActivityTabListener<?>> listener = new ArrayList<EventLogActivityTabListener<?>>();
	
	final static int GUI_LOG_TAB_ACTIVE =1;
	final static int CLIENT_LOG_TAB_ACTIVE =2;
	
	@Override
	public void onCreate(Bundle savedInstanceState) {

	    super.onCreate(savedInstanceState);
        setContentView(R.layout.eventlog); 
        
        // setup action bar        
		// add by wangtao
        //ActionBar actionBar = getSupportActionBar();
		ActionBar actionBar = getActionBar();
		actionBar.setHomeButtonEnabled(true);
		// end add
        actionBar.setTitle(R.string.menu_eventlog);

//        EventLogActivityTabListener<EventLogClientFragment> clientListener = new EventLogActivityTabListener<EventLogClientFragment>(this, getString(R.string.eventlog_client_header), EventLogClientFragment.class);
//        listener.add(clientListener);
//        
//        Tab tab = actionBar.newTab()
//                .setText(R.string.eventlog_client_header)
//                .setTabListener(clientListener);
//        actionBar.addTab(tab);

        actionBar.setDisplayHomeAsUpEnabled(true);
        
        clientFrag = new EventLogClientFragment();
        FragmentManager fragmentManager = this.getSupportFragmentManager();
        fragmentManager.beginTransaction().replace(R.id.content_frame, clientFrag).commit();
        
		doBindService();
	}
	
	@Override
	protected void onDestroy() {
	    doUnbindService();
	    super.onDestroy();
	}
	
	/*
	 * Service binding part
	 * only necessary, when function on monitor instance has to be called
	 */
	private ServiceConnection mConnection = new ServiceConnection() {
	    public void onServiceConnected(ComponentName className, IBinder service) {
	    	if(Logging.VERBOSE) Log.d(Logging.TAG,"EventLogActivity onServiceConnected");
	        monitor = IMonitor.Stub.asInterface(service);
		    mIsBound = true;
		    
		    // initialize default fragment
		    clientFrag.init();
	    }

	    public void onServiceDisconnected(ComponentName className) {
	        monitor = null;
	        mIsBound = false;
	    }
	};

	private void doBindService() {
		if(!mIsBound) {
			getApplicationContext().bindService(new Intent(this, Monitor.class), mConnection, 0); //calling within Tab needs getApplicationContext() for bindService to work!
		}
	}

	private void doUnbindService() {
	    if (mIsBound) {
	    	getApplicationContext().unbindService(mConnection);
	        mIsBound = false;
	    }
	}
	
	public IMonitor getMonitorService() {
		if(!mIsBound) if(Logging.WARNING) Log.w(Logging.TAG, "Fragment trying to obtain serive reference, but Monitor not bound in EventLogActivity");
		return monitor;
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
	    MenuInflater inflater = getMenuInflater();
		inflater.inflate(R.menu.eventlog_menu, menu);

		return true;
	}
	
	@Override
	public boolean onOptionsItemSelected(MenuItem item) {
	    switch (item.getItemId()) {
	    	case android.R.id.home:
	    		finish();
	        	return true;
			case R.id.refresh:
				updateCurrentFragment();
				return true;
			case R.id.email_to:
				onEmailTo();
				return true;
			case R.id.copy:
				onCopy();
				return true;
		}
		return super.onOptionsItemSelected(item);
	}
	
	private int getActiveLog() {
		return CLIENT_LOG_TAB_ACTIVE;
	}
	
	private void updateCurrentFragment(){
		clientFrag.update();
	}
	
	private void onCopy() {
		try {
			ClipboardManager clipboard = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE); 
			clipboard.setText(getLogDataAsString());
			Toast.makeText(getApplicationContext(), R.string.eventlog_copy_toast, Toast.LENGTH_SHORT).show();
		} catch(Exception e) {if(Logging.WARNING) Log.w(Logging.TAG,"onCopy failed");}
	}
	
	private void onEmailTo() {
		try {
			String emailText = getLogDataAsString();
			
			Intent emailIntent = new Intent(android.content.Intent.ACTION_SEND);
	
		    // Put together the email intent		
			emailIntent.setType("plain/text");
			emailIntent.putExtra(android.content.Intent.EXTRA_SUBJECT, getString(R.string.eventlog_email_subject));
	
			emailIntent.putExtra(android.content.Intent.EXTRA_TEXT, emailText);
			
			// Send it off to the Activity-Chooser
			startActivity(Intent.createChooser(emailIntent, "Send mail..."));	
		} catch(Exception e) {if(Logging.WARNING) Log.w(Logging.TAG,"onEmailTo failed");}
	}
	
	// returns the content of the log as string
	// clientLog = true: client log
	// clientlog = false: gui log
	private String getLogDataAsString() {
		StringBuffer text = new StringBuffer();
		int type = getActiveLog();
		if(type == CLIENT_LOG_TAB_ACTIVE) {
			// client log
			text.append(getString(R.string.eventlog_client_header) + "\n\n");
		    for (int index = 0; index < clientLogList.getCount(); index++) {
				text.append(clientLogListAdapter.getDate(index));
				text.append("|");
				text.append(clientLogListAdapter.getProject(index));
				text.append("|");
				text.append(clientLogListAdapter.getMessage(index));
				text.append("\n");
			}
		    // gui log
		    text.append("\n\n" + getString(R.string.eventlog_gui_header) + "\n\n");
		    for (String line : getGUILog()) {
		    	text.append(line);
		    	text.append("\n");
		    }
		} else if(Logging.WARNING) Log.w(Logging.TAG,"EventLogActivity could not determine which log active.");
		return text.toString();
	}
	
	private ArrayList<String> getGUILog() {
		ArrayList<String> guiLogData = new ArrayList<String>();
		try {
			String logLevelFilter = Logging.TAG;
			switch(Logging.LOGLEVEL){
			case 0: return guiLogData;
			case 1:
				logLevelFilter += ":E";
				break;
			case 2:
				logLevelFilter += ":W";
				break;
			case 3:
				logLevelFilter += ":I";
				break;
			case 4:
				logLevelFilter += ":D";
				break;
			case 5:
				logLevelFilter += ":V";
				break;
			}
			Process process = Runtime.getRuntime().exec("logcat -d -v time " + logLevelFilter + " *:S");
			// filtering logcat output by application package is not possible on command line
			// devices with SDK > 13 will automatically "session filter"
			BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(process.getInputStream()));

			String line = "";
			int x = 0;
			while ((line = BOINCUtils.readLineLimit(bufferedReader, 4096)) != null) {
				if(x > 1) guiLogData.add(line); // cut off first two lines, prepend to array (most current on top)
				x++;
			}
			if(Logging.VERBOSE) Log.v(Logging.TAG, "readLogcat read " + guiLogData.size() + " lines.");
		} catch (IOException e) {if(Logging.WARNING) Log.w(Logging.TAG, "readLogcat failed", e);}
		
		return guiLogData;
	}
}