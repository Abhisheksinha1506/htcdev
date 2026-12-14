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

import com.htc.ptg.R;
import android.content.Context;

public class PrefsListItemWrapper {
	
	public Context ctx;
	public Integer ID;
	public Integer categoryID;
	public Boolean isCategory;
	public Boolean isReadOnly;
	public String header;
	public String description = "";
	
	// Constructor for elements
	public PrefsListItemWrapper (Context ctx, Integer ID, Integer categoryID) {
		this.ctx = ctx;
		this.ID = ID;
		this.header = ctx.getString(ID);
		this.categoryID = categoryID;
		this.isCategory = false;
		this.isReadOnly = false;
		
		switch(ID) {
		case R.string.prefs_power_source_header:
			description = ctx.getString(R.string.prefs_power_source_description);
		}
		// further description mapping see PrefsListItemWrapperValue class
	}
	
	public PrefsListItemWrapper (Context ctx, Integer ID, Integer categoryID, Boolean readOnly) {
		this(ctx, ID, categoryID);
		this.isReadOnly = readOnly; 
	}
	
	// Constructor for categories
	public PrefsListItemWrapper (Context ctx, Integer ID, Boolean isCategory) {
		this.ctx = ctx;
		this.ID = ID;
		this.isCategory = isCategory;
	}
}
