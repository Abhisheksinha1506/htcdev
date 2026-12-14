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
package com.htc.ptg.adapter;

import java.util.ArrayList;

import com.htc.ptg.PrefsFragment;
import com.htc.ptg.R;
import com.htc.sense.widget.HtcCheckBox;
import com.htc.sense.widget.HtcListItemSeparator;

import android.app.Activity;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

public class PrefsListAdapter extends ArrayAdapter<PrefsListItemWrapper>{
	
	//private final String TAG = "PrefsListAdapter";
	private ArrayList<PrefsListItemWrapper> entries;
    private Activity activity;
    private PrefsFragment frag;
    
    public PrefsListAdapter(Activity a, PrefsFragment frag, ListView lv, int textViewResourceId, ArrayList<PrefsListItemWrapper> entries) {
        super(a, textViewResourceId, entries);
        this.entries = entries;
        this.activity = a;
        this.frag = frag;
        
        lv.setAdapter(this);
        lv.setOnItemClickListener(new AdapterView.OnItemClickListener() {
			@Override
			public void onItemClick(AdapterView<?> arg0, View view, int position, long arg3) {
				final PrefsListItemWrapper listItem = getItem(position);
				if(listItem instanceof PrefsListItemWrapperBool) {
					HtcCheckBox checkbox = (HtcCheckBox) view.findViewById(R.id.checkbox);
					PrefsListAdapter.this.frag.new BoolOnClick(listItem.ID, checkbox).onClick(view);
				} else {
					PrefsListAdapter.this.frag.new ValueOnClick(listItem).onClick(view);
				}
			}
		});
    }
 
    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
    	
        View v = convertView;
        LayoutInflater vi = (LayoutInflater)activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
        
    	PrefsListItemWrapper listItem = entries.get(position);
    	
    	if(listItem.isCategory) { // item is category
    		HtcListItemSeparator separator = (HtcListItemSeparator) new HtcListItemSeparator(this.activity);
    		separator.setText(HtcListItemSeparator.TEXT_LEFT, activity.getString(listItem.ID));
    		v = separator;
    	} else { // item is element
	    	if(listItem instanceof PrefsListItemWrapperBool) {
	    		v = vi.inflate(R.layout.prefs_layout_listitem_bool, null);
	    		TextView checkboxTitle = (TextView) v.findViewById(R.id.checkbox_title);
	    		HtcCheckBox checkbox = (HtcCheckBox) v.findViewById(R.id.checkbox);
	    		checkboxTitle.setText(((PrefsListItemWrapperBool) listItem).header);
	        	checkbox.setChecked(((PrefsListItemWrapperBool) listItem).getStatus());
	        	if (((PrefsListItemWrapperBool) listItem).isReadOnly) {
	        		checkbox.setVisibility(View.GONE);
	        		v.setOnClickListener(null);
	        	} else {
	        		checkbox.setVisibility(View.VISIBLE);
	        	}
	    	} else if(listItem instanceof PrefsListItemWrapperValue) {
	    		PrefsListItemWrapperValue item = (PrefsListItemWrapperValue) listItem;
	    		v = vi.inflate(R.layout.prefs_layout_listitem, null);
	    		TextView header = (TextView) v.findViewById(R.id.header);
	    		header.setText(item.header);
	    		TextView description = (TextView) v.findViewById(R.id.description);
	    		description.setText(item.description);
	    		
	    		String value = item.status.toString();
	    		if(item.isPct || item.isNumber) {
	    			value = "" + item.status.intValue();
	    		} 
	    		TextView status = (TextView) v.findViewById(R.id.status);
	    		status.setText(value + " " + item.unit);
	    	} else {
	    		v = vi.inflate(R.layout.prefs_layout_listitem, null);
	    		TextView header = (TextView) v.findViewById(R.id.header);
	    		header.setText(listItem.header);
	    		if(listItem.ID == R.string.prefs_client_log_flags_header) {
		    		TextView description = (TextView) v.findViewById(R.id.description);
		    		description.setVisibility(View.GONE);
		    		TextView status = (TextView) v.findViewById(R.id.status);
		    		status.setVisibility(View.INVISIBLE);
	    		} else if(listItem.ID == R.string.prefs_power_source_header) {
		    		TextView description = (TextView) v.findViewById(R.id.description);
		    		description.setText(listItem.description);
		    		TextView status = (TextView) v.findViewById(R.id.status);
		    		status.setVisibility(View.INVISIBLE);
	    		}
	    	}
    	}
    	
        return v;
    }
}
