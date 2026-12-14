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
import com.htc.ptg.utils.Logging;
import com.htc.sense.widget.HtcFooterTextButton;

import android.os.Bundle;
import android.support.v4.app.FragmentActivity;
import android.util.Log;
import android.view.View;
import android.webkit.WebView;

/**
 * Activity shown at start. Forwards to BOINCActivity automatically, once Monitor has connected to Client and received first data via RPCs.
 * This Activity can not be navigated to, it is also not part of the history stack.
 * Is also shown during shutdown.
 * Long click on the BOINC logo brings up the EventLog, in case their is a problem with the RPC connection that needs to be debugged.
 * @author Joachim Fritzsch
 *
 */
public class TermsOfUseActivity extends FragmentActivity {
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		if(Logging.DEBUG) Log.d(Logging.TAG, "TermsOfUseActivity onCreate()");
		
		super.onCreate(savedInstanceState);
		setContentView(R.layout.terms_of_use_layout);
		
		setupView();
	}
	
	@Override
	protected void onResume() { // gets called by system every time activity comes to front. after onCreate upon first creation
    	if(Logging.DEBUG) Log.d(Logging.TAG, "TermsOfUseActivity onResume()");
	    super.onResume();
	}

	@Override
	protected void onPause() { // gets called by system every time activity loses focus.
    	if(Logging.DEBUG) Log.d(Logging.TAG, "TermsOfUseActivity onPause()");
	    super.onPause();
	}
	
	@Override
	protected void onDestroy() {
    	if(Logging.DEBUG) Log.d(Logging.TAG, "TermsOfUseActivity onDestroy()");
	    super.onDestroy();
	}
	
	private void setupView() {
		getActionBar().setTitle(R.string.terms_of_use_title);
		
		HtcFooterTextButton disagree = (HtcFooterTextButton) findViewById(R.id.button_disagree);
		HtcFooterTextButton agree = (HtcFooterTextButton) findViewById(R.id.button_agree);
		WebView webView = (WebView) findViewById(R.id.webView);
		
		webView.loadUrl("file:///android_res/raw/tou.html");
		
		disagree.setOnClickListener(new OnDisagreeClickListener());
		agree.setOnClickListener(new OnAgreeClickListener());
	}
	
	private class OnDisagreeClickListener implements View.OnClickListener {
		@Override
		public void onClick(View v) {
			setResult(RESULT_CANCELED);
			finish();
		}
	}
	
	private class OnAgreeClickListener implements View.OnClickListener {
		@Override
		public void onClick(View v) {
			setResult(RESULT_OK);
			finish();
		}
	}
}
