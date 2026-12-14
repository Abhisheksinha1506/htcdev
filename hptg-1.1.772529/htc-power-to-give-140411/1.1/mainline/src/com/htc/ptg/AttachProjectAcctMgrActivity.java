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
import com.htc.ptg.utils.*;
import com.htc.sense.widget.HtcAlertDialog;
import com.htc.sense.widget.HtcEditText;
import com.htc.sense.widget.HtcListItemSeparator;

import android.app.ActionBar;
import android.app.Activity;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.support.v4.app.NavUtils;
// delete by wangtao for remove V7.Lib
//import android.support.v7.app.ActionBar;
//import android.support.v7.app.ActionBarActivity;
// end delete
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
//delete ActionBarActivity by wangtao for remove V7.Lib
public class AttachProjectAcctMgrActivity extends Activity/*ActionBarActivity*/{
	
	private static final int REQUEST_CODE_FIRST_TIME_SETUP = 0;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {  
        super.onCreate(savedInstanceState);  
        if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectAcctMgrActivity onCreate"); 
        
		// setup layout
		setContentView(R.layout.attach_project_acctmgr_layout);
		setupView();
		
		// set up action bar
		// add by wangtao
        //ActionBar actionBar = getSupportActionBar();
		ActionBar actionBar = getActionBar();
		actionBar.setHomeButtonEnabled(true);
		// end add
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setTitle(R.string.attachproject_acctmgr_header);
    }
    
	@Override
	protected void onDestroy() {
    	if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectAcctMgrActivity onDestroy");
	    super.onDestroy();
	}
	
	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data) {
		if (requestCode == REQUEST_CODE_FIRST_TIME_SETUP) {
			if(resultCode == RESULT_OK) {
				if (Logging.DEBUG) Log.d(Logging.TAG, "finish AttachProjectAcctMgrActivity to complete first time setup");
				setResult(RESULT_OK);
				finish();
			}
		}
	}
	
	private void setupView() {
		// set separator text
		((HtcListItemSeparator) findViewById(R.id.url_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_acctmgr_header_url);
		((HtcListItemSeparator) findViewById(R.id.name_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_acctmgr_header_name);
		((HtcListItemSeparator) findViewById(R.id.pwd_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_acctmgr_header_pwd);
		((HtcListItemSeparator) findViewById(R.id.pwd_confirm_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_acctmgr_header_pwd_confirm);
		
		// setup event listener
		findViewById(R.id.button_add).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				addAcctMgrClick(v);
			}
		});
	}
	
	// onclick of button
	public void addAcctMgrClick(View view) {		
		// get user input
		HtcEditText urlInput = (HtcEditText) findViewById(R.id.url_input);
		HtcEditText nameInput = (HtcEditText) findViewById(R.id.name_input);
		HtcEditText pwdInput = (HtcEditText) findViewById(R.id.pwd_input);
		HtcEditText pwdConfirmInput = (HtcEditText) findViewById(R.id.pwd_confirm_input);
		String url = urlInput.getText().toString();
		String name = nameInput.getText().toString();
		String pwd = pwdInput.getText().toString();
		String pwdConfirm = pwdConfirmInput.getText().toString();
		
		// verify and start AttachProjectWorkingActivity
		if(verifyInput(url, name, pwd, pwdConfirm)){
			Intent intent = new Intent(this, AttachProjectWorkingActivity.class);
			intent.putExtra("action", AttachProjectWorkingActivity.ACTION_ACCTMGR);
			intent.putExtra("projectUrl", url);
			intent.putExtra("userName", name);
			intent.putExtra("pwd", pwd);
			
			boolean isFirstTimeSetup = getIntent().getBooleanExtra("firstTimeSetup", true);
			if (isFirstTimeSetup) {
				intent.putExtra("firstTimeSetup", true);
				startActivityForResult(intent, REQUEST_CODE_FIRST_TIME_SETUP);
			} else {
				startActivity(intent);
			}
		}
	}
	
	private Boolean verifyInput(String url, String name, String pwd, String pwdConfirm) {
		int stringResource = R.string.attachproject_error_unknown;
		Boolean success = true;
		
		// check input
		if(url.length() == 0) {
			stringResource = R.string.attachproject_error_no_url;
			success = false;
		}
		else if(name.length() == 0) {
			stringResource = R.string.attachproject_error_no_name;
			success = false;
		}
		else if(pwd.length() == 0) {
			stringResource = R.string.attachproject_error_no_pwd;
			success = false;
		}
		else if(!pwd.equals(pwdConfirm)) {
			stringResource = R.string.attachproject_error_pwd_no_match;
			success = false;
		}
		
		if(!success) {
			showWarning(stringResource);
		}
		
		return success;
	}
	
	private void showWarning(int stringResource) {
		final Dialog dialog = new HtcAlertDialog.Builder(this)
		.setTitle(R.string.st_warning)
		.setMessage(stringResource)
		.setPositiveButton(R.string.va_ok, new DialogInterface.OnClickListener() {
			@Override
			public void onClick(DialogInterface dialog, int which) {
				dialog.dismiss();
			}
		})
		.create();
		dialog.show();
	}
}
