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
// delete by wangtao for remove v7.Lib
//import android.support.v7.app.ActionBar;
//import android.support.v7.app.ActionBarActivity;
// end delete
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

//delete ActionBarActivity by wangtao for remove v7.Lib
public class AttachProjectRegistrationActivity extends Activity/*ActionBarActivity*/{
	
	private static final int REQUEST_CODE_FIRST_TIME_SETUP = 0;
	
	private String projectUrl;
	private String webRpcUrlBase; // might be empty
	private String projectName;
	private Integer minPwdLength;
	private Boolean usesName;
	
    @Override
    public void onCreate(Bundle savedInstanceState) {  
        super.onCreate(savedInstanceState);  
        if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectRegistrationActivity onCreate"); 

    	//parse master url from intent extras
        try {
        	projectUrl = getIntent().getCharSequenceExtra("projectUrl").toString();
        	webRpcUrlBase = getIntent().getCharSequenceExtra("webRpcUrlBase").toString();
        	projectName = getIntent().getCharSequenceExtra("projectName").toString();
        	minPwdLength = getIntent().getIntExtra("minPwdLength", 0);
        	usesName = getIntent().getBooleanExtra("usesName", false);
        	if(Logging.DEBUG) Log.d(Logging.TAG,"intent extras: " + projectUrl + projectName + minPwdLength);
        } catch (Exception e) {
        	if(Logging.WARNING) Log.w(Logging.TAG, "error while parsing url", e);
        	finish(); // no point to continue without url
        }
        
		// setup layout
		setContentView(R.layout.attach_project_registration_layout);
		setupView();
        
        // setup action bar
		// add by wangtao
        //ActionBar actionBar = getSupportActionBar();
		ActionBar actionBar = getActionBar();
		actionBar.setHomeButtonEnabled(true);
		// end add
        actionBar.setDisplayHomeAsUpEnabled(true);
        actionBar.setTitle(getString(R.string.attachproject_registration_header) + " " + projectName);
        
		TextView urlTv = (TextView) findViewById(R.id.url);
		urlTv.setText(projectUrl);
    }
    
	@Override
	protected void onDestroy() {
    	if(Logging.DEBUG) Log.d(Logging.TAG, "AttachProjectRegistrationActivity onDestroy");
	    super.onDestroy();
	}
	
	@Override
	protected void onActivityResult (int requestCode, int resultCode, Intent data) {
		if (requestCode == REQUEST_CODE_FIRST_TIME_SETUP) {
			if(resultCode == RESULT_OK) {
				if (Logging.DEBUG) Log.d(Logging.TAG, "finish AttachProjectRegistrationActivity to complete first time setup");
				setResult(RESULT_OK);
				finish();
			}
		}
	}
	
	private void setupView() {
		// set separator text
		((HtcListItemSeparator) findViewById(R.id.url_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_url);
		((HtcListItemSeparator) findViewById(R.id.email_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_email);
		((HtcListItemSeparator) findViewById(R.id.username_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_username);
		((HtcListItemSeparator) findViewById(R.id.teamname_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_teamname);
		((HtcListItemSeparator) findViewById(R.id.pwd_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_pwd);
		((HtcListItemSeparator) findViewById(R.id.pwd_confirm_input_header)).setText(HtcListItemSeparator.TEXT_LEFT, R.string.attachproject_registration_header_pwd_confirm);
		
		// set event listener
		findViewById(R.id.registration_button).setOnClickListener(new View.OnClickListener() {
			@Override
			public void onClick(View v) {
				register(v);
			}
		});
	}
	
	// onclick of button
	public void register (View view) {		
		// get user input
		HtcEditText emailInput = (HtcEditText) findViewById(R.id.email_input);
		HtcEditText userInput = (HtcEditText) findViewById(R.id.username_input);
		HtcEditText teamInput = (HtcEditText) findViewById(R.id.teamname_input);
		HtcEditText pwdInput = (HtcEditText) findViewById(R.id.pwd_input);
		HtcEditText pwdConfirmInput = (HtcEditText) findViewById(R.id.pwd_confirm_input);
		String email = emailInput.getText().toString();
		String user = userInput.getText().toString();
		String team = teamInput.getText().toString();
		String pwd = pwdInput.getText().toString();
		String pwdConfirm = pwdConfirmInput.getText().toString();
		
		// verify and start AttachProjectWorkingActivity
		if(verifyInput(email, user, team, pwd, pwdConfirm, usesName)){
			Intent intent = new Intent(this, AttachProjectWorkingActivity.class);
			intent.putExtra("action", AttachProjectWorkingActivity.ACTION_REGISTRATION);
			intent.putExtra("usesName", false);
			intent.putExtra("projectUrl", projectUrl);
			intent.putExtra("webRpcUrlBase", webRpcUrlBase); // might be empty
			intent.putExtra("projectName", projectName);
			intent.putExtra("userName", user);
			intent.putExtra("teamName", team);
			intent.putExtra("eMail", email);
			intent.putExtra("pwd", pwd);
			
			boolean isFirstTimeSetup = getIntent().getBooleanExtra("firstTimeSetup", false);
			if (isFirstTimeSetup) {
				intent.putExtra("firstTimeSetup", true);
				startActivityForResult(intent, REQUEST_CODE_FIRST_TIME_SETUP);
			} else {
				startActivity(intent);
			}
		}
	}
	
	private Boolean verifyInput(String email, String user, String team, String pwd, String pwdConfirm, Boolean usesName) {
		int stringResource = R.string.attachproject_error_unknown;
		Boolean success = true;
		
		// check input
		if(email.length() == 0) {
			stringResource = R.string.attachproject_error_no_email;
			success = false;
		}
		else if(usesName && user.length() == 0) {
			stringResource = R.string.attachproject_error_no_name;
			success = false;
		}
		else if(pwd.length() == 0) {
			stringResource = R.string.attachproject_error_no_pwd;
			success = false;
		}
		else if(pwd.length() < minPwdLength) {
			stringResource = R.string.attachproject_error_short_pwd;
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
