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

import android.os.Bundle;
import android.support.v4.app.Fragment;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

public class WelcomeFragment extends Fragment {

	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    	if(Logging.VERBOSE) Log.d(Logging.TAG,"WelcomeFragment onCreateView");
    	View layout = inflater.inflate(R.layout.welcome_fragment_layout, container, false);
    	
    	// make link in welcome message clickable
    	TextView welcomeMessage = (TextView) layout.findViewById(R.id.welcome_message);
    	welcomeMessage.setMovementMethod(LinkMovementMethod.getInstance());
    	
		return layout;
	}

	@Override
	public void onResume() {
		if(Logging.DEBUG) Log.d(Logging.TAG, "WelcomeFragment onResume()");
		super.onResume();
	}
	
	@Override
	public void onPause() {
		//unregister receiver, so there are not multiple intents flying in
		if(Logging.DEBUG) Log.d(Logging.TAG,"WelcomeFragment remove receiver");
		super.onPause();
	}
}
