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

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.RemoteException;
import android.support.v4.app.DialogFragment;
import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.util.Log;
import android.util.SparseBooleanArray;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import com.htc.ptg.R;
import com.htc.ptg.adapter.PrefsListAdapter;
import com.htc.ptg.adapter.PrefsListItemWrapper;
import com.htc.ptg.adapter.PrefsListItemWrapperBool;
import com.htc.ptg.adapter.PrefsListItemWrapperValue;
import com.htc.ptg.adapter.PrefsSelectionDialogListAdapter;
import com.htc.ptg.client.ClientNotification;

import com.htc.ptg.rpc.GlobalPreferences;
import com.htc.ptg.rpc.HostInfo;
import com.htc.ptg.utils.Logging;
import com.htc.sense.widget.HtcAlertDialog;
import com.htc.sense.widget.HtcCheckBox;
import com.htc.sense.widget.HtcEditText;
import com.htc.sense.widget.HtcSeekBar;

public class PrefsFragment extends Fragment {
	
	private static PrefsFragment currentFragment = null;
	
	private ListView lv;
	private PrefsListAdapter listAdapter;
	
	private ArrayList<PrefsListItemWrapper> data = new ArrayList<PrefsListItemWrapper>(); //Adapter for list data
	private GlobalPreferences clientPrefs = null; //preferences of the client, read on every onResume via RPC
	//private AppPreferences appPrefs = null; //Android specific preferences, singleton of monitor
	private HostInfo hostinfo = null;
	
	@Override
	public void onAttach(Activity activity) {
		super.onAttach(activity);
		currentFragment = this;
	}
	
	@Override
	public void onDetach() {
		super.onDetach();
		currentFragment = null;
	}
	
	// fragment lifecycle: 2.
	@Override
	public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
    	if(Logging.VERBOSE) Log.d(Logging.TAG,"ProjectsFragment onCreateView");
        // Inflate the layout for this fragment
    	View layout = inflater.inflate(R.layout.prefs_layout, container, false);
		lv = (ListView) layout.findViewById(R.id.listview);
        listAdapter = new PrefsListAdapter(getActivity(), this, lv, R.id.listview,data);
		return layout;
	}

	// fragment lifecycle: 1.
	@Override
	public void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
	}

	// fragment lifecycle: 3.
	@Override
	public void onResume() {
		super.onResume();
		try {
			populateLayout();
		} catch (RemoteException e) {
	    	if(Logging.ERROR) Log.e(Logging.TAG,"ProjectsFragment populateLayout:" + e.getLocalizedMessage());
		}
	}
	
	private Boolean getPrefs() {
		// try to get current client status from monitor
		//ClientStatus status;
		try{
			//status  = Monitor.getClientStatus();
			clientPrefs = BOINCActivity.monitor.getPrefs();
		} catch (Exception e){
			if(Logging.WARNING) Log.w(Logging.TAG,"PrefsActivity: Could not load data, clientStatus not initialized.");
			e.printStackTrace();
			return false;
		}
		//clientPrefs = status.getPrefs(); //read prefs from client via rpc
		if(clientPrefs == null) {
			if(Logging.DEBUG) Log.d(Logging.TAG, "readPrefs: null, return false");
			return false;
		}
		//if(Logging.DEBUG) Log.d(Logging.TAG, "readPrefs done");
		return true;
	}
	
	private Boolean getHostInfo() {
		// try to get current client status from monitor
		//ClientStatus status;
		
		try{
			//status  = Monitor.getClientStatus();
			hostinfo = BOINCActivity.monitor.getHostInfo();
		} catch (Exception e){
			if(Logging.WARNING) Log.w(Logging.TAG,"PrefsActivity: Could not load data, clientStatus not initialized.");
			e.printStackTrace();
			return false;
		}
		//hostinfo = status.getHostInfo(); //Get the hostinfo from client via rpc
		if(hostinfo == null) {
			if(Logging.DEBUG) Log.d(Logging.TAG, "getHostInfo: null, return false");
			return false;
		}
		return true;
	}
	
	private void populateLayout() throws RemoteException{
		
		if(!getPrefs() || BOINCActivity.monitor == null || !getHostInfo()) {
			if(Logging.ERROR) Log.e(Logging.TAG, "PrefsFragment.populateLayout returns, data is not present");
			return;
		}
		
		data.clear();
		
		Boolean advanced = BOINCActivity.monitor.getShowAdvanced();
		Boolean stationaryDeviceMode = BOINCActivity.monitor.getStationaryDeviceMode();
		Boolean stationaryDeviceSuspected = BOINCActivity.monitor.isStationaryDeviceSuspected();

		// general
    	data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_general,true));
		data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_autostart_header,R.string.prefs_category_general,BOINCActivity.monitor.getAutostart()));
		data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_show_notification_header,R.string.prefs_category_general,BOINCActivity.monitor.getShowNotification()));
		data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_show_advanced_header,R.string.prefs_category_general,BOINCActivity.monitor.getShowAdvanced()));
		if(!stationaryDeviceMode) data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_suspend_when_screen_on,R.string.prefs_category_general,BOINCActivity.monitor.getSuspendWhenScreenOn()));
		// network
    	data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_network,true));
		data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_network_wifi_only_header,R.string.prefs_category_network,clientPrefs.network_wifi_only,true));
//		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_network_daily_xfer_limit_mb_header,R.string.prefs_category_network,clientPrefs.daily_xfer_limit_mb));
    	// power
		data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_power,true));
		if(stationaryDeviceSuspected) { // API indicates that there is no battery, offer opt-in preference for stationary device mode
			data.add(new PrefsListItemWrapperBool(getActivity(),R.string.prefs_stationary_device_mode_header,R.string.prefs_category_power,BOINCActivity.monitor.getStationaryDeviceMode()));
		}
		if(!stationaryDeviceMode) { // client would compute regardless of battery preferences, so only show if that is not the case
			data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_power_source_header,R.string.prefs_category_power));
			data.add(new PrefsListItemWrapperValue(getActivity(),R.string.battery_charge_min_pct_header,R.string.prefs_category_power,clientPrefs.battery_charge_min_pct));
			if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.battery_temperature_max_header,R.string.prefs_category_power,clientPrefs.battery_max_temperature));
		}
		// cpu
		if(advanced) data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_cpu,true));
		if(advanced && hostinfo.p_ncpus > 1) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_cpu_number_cpus_header,R.string.prefs_category_cpu,pctCpuCoresToNumber(clientPrefs.max_ncpus_pct)));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_cpu_time_max_header,R.string.prefs_category_cpu,clientPrefs.cpu_usage_limit));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_cpu_other_load_suspension_header,R.string.prefs_category_cpu,clientPrefs.suspend_cpu_usage));
		// storage
		if(advanced) data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_storage,true));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_disk_max_pct_header,R.string.prefs_category_storage,clientPrefs.disk_max_used_pct));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_disk_min_free_gb_header,R.string.prefs_category_storage,clientPrefs.disk_min_free_gb));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_disk_access_interval_header,R.string.prefs_category_storage,clientPrefs.disk_interval));
		// memory
		if(advanced) data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_memory,true));
		if(advanced) data.add(new PrefsListItemWrapperValue(getActivity(),R.string.prefs_memory_max_idle_header,R.string.prefs_category_memory,clientPrefs.ram_max_used_idle_frac));
		// debug
//		if(advanced) data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_category_debug,true));
//		if(advanced) data.add(new PrefsListItemWrapper(getActivity(),R.string.prefs_client_log_flags_header,R.string.prefs_category_debug));

		updateLayout();
	}
	
	private void updateLayout(){
		listAdapter.notifyDataSetChanged();
	}

	// updates list item of boolean preference
	// requires updateLayout to be called afterwards
	private void updateBoolPref(int ID, Boolean newValue) {
		if(Logging.DEBUG) Log.d(Logging.TAG, "updateBoolPref for ID: " + ID + " value: " + newValue);
		for (PrefsListItemWrapper item: data) {
			if(item.ID == ID){
				((PrefsListItemWrapperBool) item).setStatus(newValue);
				continue;
			}
		}
	}
	
	// updates list item of value preference
	// requires updateLayout to be called afterwards
	private void updateValuePref(int ID, Double newValue) {
		if(Logging.DEBUG) Log.d(Logging.TAG, "updateValuePref for ID: " + ID + " value: " + newValue);
		for (PrefsListItemWrapper item: data) {
			if(item.ID == ID){
				((PrefsListItemWrapperValue) item).status = newValue;
				continue;
			}
		}
	}
	
	private void setupSliderDialog(PrefsListItemWrapper item, final Dialog dialog) {
		final PrefsListItemWrapperValue valueWrapper = (PrefsListItemWrapperValue) item;
		dialog.setContentView(R.layout.prefs_layout_dialog_pct);
		TextView sliderProgress = (TextView) dialog.findViewById(R.id.seekbar_status);
		SeekBar slider = (SeekBar) dialog.findViewById(R.id.seekbar);
		
		if (valueWrapper.ID == R.string.battery_charge_min_pct_header || 
			valueWrapper.ID == R.string.prefs_disk_max_pct_header || 
			valueWrapper.ID == R.string.prefs_cpu_time_max_header ||
			valueWrapper.ID == R.string.prefs_cpu_other_load_suspension_header) {
			
			sliderProgress.setText(valueWrapper.status.intValue() + " " + getString(R.string.prefs_unit_pct));
			Double seekBarDefault = valueWrapper.status / 10;
			slider.setProgress(seekBarDefault.intValue());
			slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
		        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){
		        	String progressString = (progress * 10) + " " + getString(R.string.prefs_unit_pct);
		        	TextView sliderProgress = (TextView) dialog.findViewById(R.id.seekbar_status);
		            sliderProgress.setText(progressString);
		        }
				@Override
				public void onStartTrackingTouch(SeekBar seekBar) {}
				@Override
				public void onStopTrackingTouch(SeekBar seekBar) {}
		    });
		} else if (valueWrapper.ID == R.string.prefs_memory_max_idle_header) {
			sliderProgress.setText(valueWrapper.status.intValue() + " " + getString(R.string.prefs_unit_pct));
			Double seekBarDefault = valueWrapper.status / 5;
			slider.setProgress(seekBarDefault.intValue());
			slider.setMax(20);
			slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
		        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){
		        	String progressString = (progress * 5) + " " + getString(R.string.prefs_unit_pct);
		        	TextView sliderProgress = (TextView) dialog.findViewById(R.id.seekbar_status);
		            sliderProgress.setText(progressString);
		        }
				@Override
				public void onStartTrackingTouch(SeekBar seekBar) {}
				@Override
				public void onStopTrackingTouch(SeekBar seekBar) {}
		    });
		} else if(valueWrapper.ID == R.string.prefs_cpu_number_cpus_header) {
			if(!getHostInfo()) {
				if(Logging.WARNING) Log.w(Logging.TAG, "onItemClick missing hostInfo");
				return;
			}
			sliderProgress.setText(""+valueWrapper.status.intValue());
			slider.setMax(hostinfo.p_ncpus);
			slider.setProgress(valueWrapper.status.intValue());
			slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
				public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){
					if(progress == 0) progress = 1; // do not allow 0 cpus
					String progressString = String.valueOf(progress);
					TextView sliderProgress = (TextView) dialog.findViewById(R.id.seekbar_status);
					sliderProgress.setText(progressString);
				}
				@Override
				public void onStartTrackingTouch(SeekBar seekBar) {}
				@Override
				public void onStopTrackingTouch(SeekBar seekBar) {}
			});
		} 
		
		setupDialogButtons(item, dialog);
	}
	
	private void setupSelectionListDialog(final PrefsListItemWrapper item, final Dialog dialog) throws RemoteException{
		dialog.setContentView(R.layout.prefs_layout_dialog_selection);
		
		if(item.ID == R.string.prefs_client_log_flags_header) {
			final ArrayList<SelectionDialogOption> options = new ArrayList<SelectionDialogOption>();
			String[] array = getResources().getStringArray(R.array.prefs_client_log_flags);
			for(String option: array) options.add(new SelectionDialogOption(option));
			ListView lv = (ListView) dialog.findViewById(R.id.selection);
			new PrefsSelectionDialogListAdapter(getActivity(), lv, R.id.selection, options);

			// setup confirm button action
			Button confirm = (Button) dialog.findViewById(R.id.confirm);
			confirm.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					ArrayList<String> selectedOptions = new ArrayList<String>();
					for(SelectionDialogOption option: options) if(option.selected) selectedOptions.add(option.name);
					if(Logging.DEBUG) Log.d(Logging.TAG, selectedOptions.size() + " log flags selected");
					new SetCcConfigAsync().execute(formatOptionsToCcConfig(selectedOptions)); 
					dialog.dismiss();
				}
			});
		}else if(item.ID == R.string.prefs_power_source_header) {
			final ArrayList<SelectionDialogOption> options = new ArrayList<SelectionDialogOption>();
			options.add(new SelectionDialogOption(getResources().getString(R.string.prefs_power_source_ac), BOINCActivity.monitor.getPowerSourceAc()));
			options.add(new SelectionDialogOption(getResources().getString(R.string.prefs_power_source_usb), BOINCActivity.monitor.getPowerSourceUsb()));
			options.add(new SelectionDialogOption(getResources().getString(R.string.prefs_power_source_wireless), BOINCActivity.monitor.getPowerSourceWireless()));
//			options.add(new SelectionDialogOption(getResources().getString(R.string.prefs_power_source_battery), clientPrefs.run_on_batteries, true));
			ListView lv = (ListView) dialog.findViewById(R.id.selection);
			new PrefsSelectionDialogListAdapter(getActivity(), lv, R.id.selection, options);

			// setup confirm button action
			Button confirm = (Button) dialog.findViewById(R.id.confirm);
			confirm.setOnClickListener(new OnClickListener() {
				@Override
				public void onClick(View v) {
					try{
						for(SelectionDialogOption option: options) {
							if(option.name == getResources().getString(R.string.prefs_power_source_ac))
								BOINCActivity.monitor.setPowerSourceAc(option.selected);
							if(option.name == getResources().getString(R.string.prefs_power_source_usb))
								BOINCActivity.monitor.setPowerSourceUsb(option.selected);
							if(option.name == getResources().getString(R.string.prefs_power_source_wireless))
								BOINCActivity.monitor.setPowerSourceWireless(option.selected);
							if(option.name == getResources().getString(R.string.prefs_power_source_battery)) {
								clientPrefs.run_on_batteries = option.selected;
								new WriteClientPrefsAsync().execute(clientPrefs); //async task triggers layout update
							}
						}
						dialog.dismiss();
					} catch(RemoteException e) {}
				}
			});
		}
		
		// generic cancel button
		Button cancel = (Button) dialog.findViewById(R.id.cancel);
		cancel.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.dismiss();
			}
		});
	}
	
	private void showDailyTransferLimitDialog(PrefsListItemWrapper item) {
		DailyTransferLimitDialog.show(getFragmentManager(), item);
	}
	
	private void showPowerSourceDialog(PrefsListItemWrapper item) {
		PowerSourceDialog.setPreferences(clientPrefs);
		PowerSourceDialog.show(getFragmentManager(), item);
	}
	
	private void showBatteryChargeMinDialog(PrefsListItemWrapper item) {
		BatteryChargeMinDialog.show(getFragmentManager(), item);
	}
	
	private void showBatteryTemperatureMaxDialog(PrefsListItemWrapper item) {
		BatteryTemperatureMaxDialog.show(getFragmentManager(), item);
	}
	
	private void showCPUNumberDialog(PrefsListItemWrapper item) {
		CPUNumberDialog.setCurrentCPUNumber(pctCpuCoresToNumber(clientPrefs.max_ncpus_pct));
		CPUNumberDialog.show(getFragmentManager(), item);
	}
	
	private void showCPUTimeMaxDialog(PrefsListItemWrapper item) {
		CPUTimeMaxDialog.show(getFragmentManager(), item);
	}
	
	private void showCPUOtherLoadSuspensionDialog(PrefsListItemWrapper item) {
		CPUOtherLoadSuspensionDialog.show(getFragmentManager(), item);
	}
	
	private void showDiskMaxDialog(PrefsListItemWrapper item) {
		DiskMaxDialog.show(getFragmentManager(), item);
	}
	
	private void showDiskMinFreeDialog(PrefsListItemWrapper item) {
		DiskMinFreeDialog.show(getFragmentManager(), item);
	}
	
	private void showDiskAccessIntervalDialog(PrefsListItemWrapper item) {
		DiskAccessIntervalDialog.show(getFragmentManager(), item);
	}
	
	private void showMemoryMaxDialog(PrefsListItemWrapper item) {
		MemoryMaxDialog.show(getFragmentManager(), item);
	}
	
	private void showLogFlagsDialog(PrefsListItemWrapper item) {
		LogFlagsDialog.show(getFragmentManager(), item);
	}
		
	private void setupDialogButtons(final PrefsListItemWrapper item, final Dialog dialog) {
		// confirm
		Button confirm = (Button) dialog.findViewById(R.id.confirm);
		confirm.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
         	   if(item.ID == R.string.battery_charge_min_pct_header || 
         			item.ID == R.string.prefs_disk_max_pct_header || 
         			item.ID == R.string.prefs_cpu_time_max_header ||
         			item.ID == R.string.prefs_cpu_other_load_suspension_header) {
         		   SeekBar slider = (SeekBar) dialog.findViewById(R.id.seekbar);
         		   double value = slider.getProgress()*10;
         		   writeClientValuePreference(item.ID, value);
         	   } else if (item.ID == R.string.prefs_memory_max_idle_header) {
         		   SeekBar slider = (SeekBar) dialog.findViewById(R.id.seekbar);
         		   double value = slider.getProgress()*5;
         		   writeClientValuePreference(item.ID, value);
         	   } else if(item.ID == R.string.prefs_cpu_number_cpus_header) {
         		   SeekBar slider = (SeekBar) dialog.findViewById(R.id.seekbar);
         		   int sbProgress = slider.getProgress();
         		   if(sbProgress == 0) sbProgress = 1;
         		   double value = numberCpuCoresToPct(sbProgress);
         		   writeClientValuePreference(item.ID, value);
         	   } else if(item.ID == R.string.prefs_network_daily_xfer_limit_mb_header ||
         			   item.ID == R.string.battery_temperature_max_header ||
         			   item.ID == R.string.prefs_disk_min_free_gb_header ||
         			   item.ID == R.string.prefs_disk_access_interval_header) {
         		   EditText edit = (EditText) dialog.findViewById(R.id.Input);
         		   String input = edit.getText().toString();
         		   Double valueTmp = parseInputValueToDouble(input);
         		   if(valueTmp == null) return;
         		   double value = valueTmp;
         		   writeClientValuePreference(item.ID, value);
         	   }
         	   dialog.dismiss();
			}
		});
		// cancel
		Button cancel = (Button) dialog.findViewById(R.id.cancel);
		cancel.setOnClickListener(new OnClickListener() {
			@Override
			public void onClick(View v) {
				dialog.dismiss();
			}
		});
	}
	
	private void writeClientValuePreference(int id, double value) {
		// update preferences
		switch (id) {
		case R.string.prefs_disk_max_pct_header:
			clientPrefs.disk_max_used_pct = value;
			break;
		case R.string.prefs_disk_min_free_gb_header:
			clientPrefs.disk_min_free_gb = value;
			break;
		case R.string.prefs_disk_access_interval_header:
			clientPrefs.disk_interval = value;
			break;
		case R.string.prefs_network_daily_xfer_limit_mb_header:
			clientPrefs.daily_xfer_limit_mb = value;
			break;
		case R.string.battery_charge_min_pct_header:
			clientPrefs.battery_charge_min_pct = value;
			break;
		case R.string.battery_temperature_max_header:
			clientPrefs.battery_max_temperature = value;
			break;
		case R.string.prefs_cpu_number_cpus_header:
			clientPrefs.max_ncpus_pct = value;
			//convert value back to number for layout update
			value = pctCpuCoresToNumber(value);
			break;
		case R.string.prefs_cpu_time_max_header:
			clientPrefs.cpu_usage_limit = value;
			break;
		case R.string.prefs_cpu_other_load_suspension_header:
			clientPrefs.suspend_cpu_usage = value;
			break;
		case R.string.prefs_memory_max_idle_header:
			clientPrefs.ram_max_used_idle_frac = value;
			break;	
		default:
			if(Logging.DEBUG) Log.d(Logging.TAG,"onClick (dialog submit button), couldnt match ID");
			Toast toast = Toast.makeText(getActivity(), "ooops! something went wrong...", Toast.LENGTH_SHORT);
			toast.show();
			return;
		}
		// update list item
		updateValuePref(id, value);
		// preferences adapted, write preferences to client
		new WriteClientPrefsAsync().execute(clientPrefs);
	}
	
	private double numberCpuCoresToPct(double ncpus) {
		double pct = (ncpus / (double)hostinfo.p_ncpus) * 100;
		if(Logging.DEBUG) Log.d(Logging.TAG,"numberCpuCoresToPct: " + ncpus + hostinfo.p_ncpus + pct);
		return pct;
	}
	
	private double pctCpuCoresToNumber(double pct) {
		double ncpus = (double)hostinfo.p_ncpus * (pct / 100.0);
		if(ncpus < 1.0) ncpus = 1.0;
		return ncpus;
	}

	public Double parseInputValueToDouble(String input) {
		// parse value
		Double value = 0.0;
		try {
			input=input.replaceAll(",","."); //replace e.g. European decimal seperator "," by "."
			value = Double.parseDouble(input);
			if(Logging.DEBUG) Log.d(Logging.TAG,"parseInputValueToDouble: " + value);
			return value;
		} catch (Exception e) {
			if(Logging.WARNING) Log.w(Logging.TAG, e);
			Toast toast = Toast.makeText(getActivity(), "wrong format!", Toast.LENGTH_SHORT);
			toast.show();
			return null;
		}
	}
	
	private String formatOptionsToCcConfig(ArrayList<String> options) {
		StringBuilder builder = new StringBuilder();
		builder.append("<cc_config>\n <log_flags>\n");
	    for(String option: options) builder.append("  <" + option + "/>\n");
	    builder.append(" </log_flags>\n <options>\n </options>\n</cc_config>");
		return builder.toString();
	}
	
	public class BoolOnClick implements OnClickListener {
		
		private final Integer ID;
		private final HtcCheckBox cb;
		
		public BoolOnClick(Integer ID, HtcCheckBox cb) {
			this.ID = ID;
			this.cb = cb;
		}

		@Override
		public void onClick(View view) {
			if(Logging.DEBUG) Log.d(Logging.TAG,"onCbClick");
			final Boolean toSet = !cb.isChecked();
			try{
				switch (ID) {
				case R.string.prefs_autostart_header: //app pref
					BOINCActivity.monitor.setAutostart(toSet);
					updateBoolPref(ID, toSet);
					updateLayout();
					break;
				case R.string.prefs_show_notification_header: //app pref
					BOINCActivity.monitor.setShowNotification(toSet);
					if(toSet) ClientNotification.getInstance(getActivity()).update();
					else ClientNotification.getInstance(getActivity()).cancel();
					updateBoolPref(ID, toSet);
					updateLayout();
					break;
				case R.string.prefs_show_advanced_header: //app pref
					BOINCActivity.monitor.setShowAdvanced(toSet);
					// reload complete layout to remove/add advanced elements
					populateLayout();
					break;
				case R.string.prefs_suspend_when_screen_on: //app pref
					BOINCActivity.monitor.setSuspendWhenScreenOn(toSet);
					updateBoolPref(ID, toSet);
					updateLayout();
					break;
				case R.string.prefs_network_wifi_only_header: //client pref
					if (toSet == false) {
						final Dialog dialog = new HtcAlertDialog.Builder(getActivity())
						.setTitle(R.string.prefs_confirm_uncheck_wifi_only_title)
						.setMessage(R.string.prefs_confirm_uncheck_wifi_only_message)
						.setPositiveButton(R.string.generic_yes, new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int which) {
								clientPrefs.network_wifi_only = toSet;
								updateBoolPref(ID, toSet);
								new WriteClientPrefsAsync().execute(clientPrefs); //async task triggers layout update
							}
						})
						.setNegativeButton(R.string.generic_no, new DialogInterface.OnClickListener() {
							@Override
							public void onClick(DialogInterface dialog, int which) {
								dialog.dismiss();
							}
						})
						.create();
						dialog.show();
					} else {
						clientPrefs.network_wifi_only = toSet;
						updateBoolPref(ID, toSet);
						new WriteClientPrefsAsync().execute(clientPrefs); //async task triggers layout update
					}
					break;
				case R.string.prefs_stationary_device_mode_header: //app pref
					BOINCActivity.monitor.setStationaryDeviceMode(toSet);
					// reload complete layout to remove/add power preference elements
					populateLayout();
					break;
				}
			} catch(RemoteException e) {}
		}
		
	}
	
	public class ValueOnClick implements OnClickListener {
		
		private PrefsListItemWrapper item;
		
		public ValueOnClick(PrefsListItemWrapper wrapper) {
			this.item = wrapper;
		}

		@Override
		public void onClick(View view) {
			
			// HTC: make it read only
//			if (item.ID == R.string.prefs_cpu_number_cpus_header) {
//				return;
//			}
			
			// setup dialog layout
			switch(item.ID) {
			case R.string.prefs_network_daily_xfer_limit_mb_header:
				showDailyTransferLimitDialog(item);
				break;
			case R.string.prefs_power_source_header:
				showPowerSourceDialog(item);
				break;
			case R.string.battery_charge_min_pct_header:
				showBatteryChargeMinDialog(item);
				break;
			case R.string.battery_temperature_max_header:
				showBatteryTemperatureMaxDialog(item);
				break;
			case R.string.prefs_cpu_number_cpus_header:
				showCPUNumberDialog(item);
				break;
			case R.string.prefs_cpu_time_max_header:
				showCPUTimeMaxDialog(item);
				break;
			case R.string.prefs_cpu_other_load_suspension_header:
				showCPUOtherLoadSuspensionDialog(item);
				break;
			case R.string.prefs_disk_max_pct_header:
				showDiskMaxDialog(item);
				break;
			case R.string.prefs_disk_min_free_gb_header:
				showDiskMinFreeDialog(item);
				break;
			case R.string.prefs_disk_access_interval_header:
				showDiskAccessIntervalDialog(item);
				break;
			case R.string.prefs_memory_max_idle_header:
				showMemoryMaxDialog(item);
				break;
			case R.string.prefs_client_log_flags_header:
				showLogFlagsDialog(item);
				break;				
			default:
				if(Logging.ERROR) Log.d(Logging.TAG,"PrefsActivity onItemClick: could not map ID: " + item.ID);
				return;
			}
		}
	}
	
	private static class WriteClientPrefsAsync extends AsyncTask<GlobalPreferences,Void,Boolean> {
		@Override
		protected Boolean doInBackground(GlobalPreferences... params) {
			try {
				return BOINCActivity.monitor.setGlobalPreferences(params[0]);
			} catch (RemoteException e) {
				Log.e(Logging.TAG, "WriteClientPrefsAsync.doInBackground() exception raised", e);
				return false;
			}
		}
		
		@Override
		protected void onPostExecute(Boolean success) {
			if(Logging.DEBUG) Log.d(Logging.TAG,"WriteClientPrefsAsync returned: " + success);
			PrefsFragment.currentFragment.updateLayout();
		}
	}
	
	private static class SetCcConfigAsync extends AsyncTask<String,Void,Boolean> {
		@Override
		protected Boolean doInBackground(String... params) {
			if(Logging.DEBUG) Log.d(Logging.TAG,"SetCcConfigAsync with: " + params[0]);
			try {
				return BOINCActivity.monitor.setCcConfig(params[0]);
			} catch (RemoteException e) {
				Log.e(Logging.TAG, "SetCcConfigAsync.doInBackground() exception raised", e);
				return false;
			}
		}
	}
	
	public class SelectionDialogOption {
		public String name;
		public Boolean selected = false;
		public Boolean highlighted = false;
		
		public SelectionDialogOption(String name) {
			this.name = name;
		}
		
		public SelectionDialogOption(String name, Boolean selected) {
			this.name = name;
			this.selected = selected;
		}
		
		public SelectionDialogOption(String name, Boolean selected, Boolean highlighted) {
			this.name = name;
			this.selected = selected;
			this.highlighted = highlighted;
		}
	}
	
	public static abstract class BaseDialogFragment extends DialogFragment {
		protected static PrefsListItemWrapper item;
		
		protected static void setItem(PrefsListItemWrapper item) {
			BaseDialogFragment.item = item;
		}
	}
	
	public static class EditDialogFragment extends BaseDialogFragment {
		protected HtcEditText editText;
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			View customView = inflater.inflate(R.layout.prefs_layout_dialog_edit, null);
			editText = (HtcEditText) customView.findViewById(R.id.Input);
			
			((TextView) customView.findViewById(R.id.pref)).setText(getString(item.ID));
			
			return new HtcAlertDialog.Builder(getActivity())
				.setTitle(R.string.prefs_dialog_title)
				.setView(customView)
				.setPositiveButton(R.string.prefs_submit_button, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						onPositiveButtonClick(dialog, which);
					}
				})
				.setNegativeButton(R.string.confirm_cancel, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				})
				.create();
		}
		
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {
			String input = editText.getText().toString();
			Double valueTmp = PrefsFragment.currentFragment.parseInputValueToDouble(input);
			if(valueTmp == null) {
				return;
			}
			double value = valueTmp;
			PrefsFragment.currentFragment.writeClientValuePreference(item.ID, value);
		}
	}
	
	public static class MultiChoiceDialogFragment extends BaseDialogFragment {
		protected String[] items;
		protected boolean[] checkedItems;
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			return new HtcAlertDialog.Builder(getActivity())
				.setTitle(R.string.prefs_dialog_title_selection)
				.setMultiChoiceItems(items, checkedItems, new  DialogInterface.OnMultiChoiceClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which, boolean isChecked) {
					}
				})
				.setPositiveButton(R.string.prefs_submit_button, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						onPositiveButtonClick(dialog, which);
					}
				})
				.setNegativeButton(R.string.confirm_cancel, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				})
				.create();
		}
		
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {}
	}
	
	public static class SingleChoiceDialogFragment extends BaseDialogFragment {
		protected String[] items;
		protected int checkedItem;
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			return new HtcAlertDialog.Builder(getActivity())
				.setTitle(R.string.prefs_dialog_title_selection)
				.setSingleChoiceItems(items, checkedItem, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				})
				.setPositiveButton(R.string.prefs_submit_button, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						onPositiveButtonClick(dialog, which);
					}
				})
				.setNegativeButton(R.string.confirm_cancel, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				})
				.create();
		}
		
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {}
	}
	
	public static class SliderDialogFragment extends BaseDialogFragment {
		protected HtcSeekBar slider;
		protected TextView sliderStatus;
		
		private int maxRawValue = 100;
		private int minRawValue = 0;
		private int maxProgress = 10;
		// progress minimum is always 0
		private int increment;
		
		protected void setMaxRawValue(int value) {
			maxRawValue = value;
		}
		
		protected void setMinRawValue(int value) {
			minRawValue = value;
		}
		
		protected void setMaxProgress(int value) {
			maxProgress = value;
		}
		
		@SuppressWarnings("deprecation")
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			LayoutInflater inflater = (LayoutInflater) getActivity().getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			View customView = inflater.inflate(R.layout.prefs_layout_dialog_slider, null);
			slider = (HtcSeekBar) customView.findViewById(R.id.seekbar);
			sliderStatus = (TextView) customView.findViewById(R.id.seekbar_status);
			
			increment = (maxRawValue - minRawValue) / maxProgress;
			int rawValue = ((PrefsListItemWrapperValue) item).status.intValue();
			rawValue = Math.max(rawValue, minRawValue);
			rawValue = Math.min(rawValue, maxRawValue);
			
			((TextView) customView.findViewById(R.id.pref)).setText(getString(item.ID));
			slider.setMax(maxProgress);
			updateSliderByRawValue(rawValue);
			updateSliderStatusByRawValue(rawValue);
			
			slider.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
		        public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser){
		        	updateSliderStatus(progress);
		        }
				@Override
				public void onStartTrackingTouch(SeekBar seekBar) {}
				@Override
				public void onStopTrackingTouch(SeekBar seekBar) {}
		    });
			
			return new HtcAlertDialog.Builder(getActivity())
				.setTitle(R.string.prefs_dialog_title)
				.setView(customView)
				.setPositiveButton(R.string.prefs_submit_button, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
						onPositiveButtonClick(dialog, which);
					}
				})
				.setNegativeButton(R.string.confirm_cancel, new DialogInterface.OnClickListener() {
					@Override
					public void onClick(DialogInterface dialog, int which) {
					}
				})
				.create();
		}
		
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {
			int value = progressToRawValue(slider.getProgress());
			PrefsFragment.currentFragment.writeClientValuePreference(item.ID, value);
		}
		
		protected void updateSliderByRawValue(int rawValue) {
			slider.setProgress(rawValueToProgress(rawValue));
		}
		
		protected void updateSliderStatusByRawValue(int rawValue) {
			sliderStatus.setText(rawValue + " " + getString(R.string.prefs_unit_pct));
		}
		
		protected void updateSliderStatus(int progress) {
			sliderStatus.setText(progressToRawValue(progress) + " " + getString(R.string.prefs_unit_pct));
		}
		
		protected int rawValueToProgress(int rawValue) {
			if (rawValue <= minRawValue) return 0;
			if (rawValue >= maxRawValue) return maxProgress;
			return (rawValue - minRawValue) / increment;
		}
		
		protected int progressToRawValue(int progress) {
			if (progress <= 0) return minRawValue;
			if (progress >= maxProgress) return maxRawValue;
			return minRawValue + increment * progress;
		}
	}
	
	public static class DailyTransferLimitDialog extends EditDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new DailyTransferLimitDialog().show(fragmentManager, "DailyTransferLimitDialog");
		}
	}
	
	public static class PowerSourceDialog extends MultiChoiceDialogFragment {
		private static GlobalPreferences clientPrefs;
		
		public static void setPreferences(GlobalPreferences clientPrefs) {
			PowerSourceDialog.clientPrefs = clientPrefs;
		}
		
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new PowerSourceDialog().show(fragmentManager, "PowerSourceDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			items = new String[] {
					getString(R.string.prefs_power_source_ac), 
					getString(R.string.prefs_power_source_usb), 
					getString(R.string.prefs_power_source_wireless), 
//					getString(R.string.prefs_power_source_battery), 
			};
			
			try {
				checkedItems = new boolean[] {
					BOINCActivity.monitor.getPowerSourceAc(), 
					BOINCActivity.monitor.getPowerSourceUsb(), 
					BOINCActivity.monitor.getPowerSourceWireless(), 
//					clientPrefs.run_on_batteries, 
				};
			} catch(RemoteException e) {}
				
			return super.onCreateDialog(savedInstanceState);
		}

		@Override
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {
			SparseBooleanArray checkedItemPos = ((HtcAlertDialog) dialog).getListView().getCheckedItemPositions();
			try {
				for (int i = 0; i < checkedItemPos.size(); ++i) {
					boolean isChecked = checkedItemPos.valueAt(i);
					switch (checkedItemPos.keyAt(i)) {
					case 0:
						BOINCActivity.monitor.setPowerSourceAc(isChecked);
						break;
					case 1:
						BOINCActivity.monitor.setPowerSourceUsb(isChecked);
						break;
					case 2:
						BOINCActivity.monitor.setPowerSourceWireless(isChecked);
						break;
					case 3:
						clientPrefs.run_on_batteries = isChecked;
						new WriteClientPrefsAsync().execute(clientPrefs); //async task triggers layout update
						break;
					}
				}
			} catch(RemoteException e) {}
		}
	}
	
	public static class BatteryChargeMinDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new BatteryChargeMinDialog().show(fragmentManager, "BatteryChargeMinDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			int maxRawValue = getResources().getInteger(R.integer.htc_battery_charge_min_pct_max);
			int minRawValue = getResources().getInteger(R.integer.htc_battery_charge_min_pct_min);
			setMaxRawValue(maxRawValue);
			setMinRawValue(minRawValue);
			setMaxProgress((maxRawValue - minRawValue) / 10);
			
			return super.onCreateDialog(savedInstanceState);
		}
	}

	public static class BatteryTemperatureMaxDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new BatteryTemperatureMaxDialog().show(fragmentManager, "BatteryTemperatureMaxDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			int maxRawValue = getResources().getInteger(R.integer.htc_battery_max_temperature_max);
			int minRawValue = getResources().getInteger(R.integer.htc_battery_max_temperature_min); 
			setMaxRawValue(maxRawValue);
			setMinRawValue(minRawValue);
			setMaxProgress(maxRawValue - minRawValue);
			
			return super.onCreateDialog(savedInstanceState);
		}
		
		@Override
		protected void updateSliderStatusByRawValue(int rawValue) {
			sliderStatus.setText(rawValue + " " + getString(R.string.prefs_unit_celcius));
		}
		
		@Override
		protected void updateSliderStatus(int progress) {
			sliderStatus.setText(progressToRawValue(progress) + " " + getString(R.string.prefs_unit_celcius));
		}
	}
	
	public static class CPUNumberDialog extends SingleChoiceDialogFragment {
		private static double currentCPUNumber = 1;
		
		public static void setCurrentCPUNumber(double currentCPUNumber) {
			CPUNumberDialog.currentCPUNumber = currentCPUNumber;
		}
		
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new CPUNumberDialog().show(fragmentManager, "CPUNumberDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			int numCPU = 1;
			if (PrefsFragment.currentFragment.getHostInfo()) {
				numCPU = PrefsFragment.currentFragment.hostinfo.p_ncpus;
			} else {
				if(Logging.WARNING) Log.w(Logging.TAG, "can not get hostInfo");
			}
			
			items = new String[numCPU];
			for (int i = 0 ; i < numCPU ; ++i) {
				items[i] = "" + (i + 1);
				if (i + 1 == currentCPUNumber) {
					checkedItem = i;
				}
			}
			
			return super.onCreateDialog(savedInstanceState);
		}
		
		@Override
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {
			int numCPU = ((HtcAlertDialog) dialog).getListView().getCheckedItemPosition() + 1; // zero base to one base
			double value = PrefsFragment.currentFragment.numberCpuCoresToPct(numCPU);
			PrefsFragment.currentFragment.writeClientValuePreference(item.ID, value);
		}
	}
	
	public static class CPUTimeMaxDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new CPUTimeMaxDialog().show(fragmentManager, "CPUTimeMaxDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			int maxRawValue = getResources().getInteger(R.integer.htc_max_cpu_usage_limit_max);
			int minRawValue = getResources().getInteger(R.integer.htc_max_cpu_usage_limit_min);
			setMaxRawValue(maxRawValue);
			setMinRawValue(minRawValue);
			setMaxProgress((maxRawValue - minRawValue) / 10);
			
			return super.onCreateDialog(savedInstanceState);
		}
	}
	
	public static class CPUOtherLoadSuspensionDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new CPUOtherLoadSuspensionDialog().show(fragmentManager, "CPUOtherLoadSuspensionDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			// HTC: set max values
			//maxRawValue = getResources().getInteger(R.integer.htc_max_suspend_cpu_usage);
			return super.onCreateDialog(savedInstanceState);
		}
	}
	
	public static class DiskMaxDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new DiskMaxDialog().show(fragmentManager, "DiskMaxDialog");
		}
	}
	
	public static class DiskMinFreeDialog extends EditDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new DiskMinFreeDialog().show(fragmentManager, "DiskMinFreeDialog");
		}
	}
	
	public static class DiskAccessIntervalDialog extends EditDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new DiskMinFreeDialog().show(fragmentManager, "DiskAccessIntervalDialog");
		}
	}
	
	public static class MemoryMaxDialog extends SliderDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new MemoryMaxDialog().show(fragmentManager, "MemoryMaxDialog");
		}

		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			int maxRawValue = 0;
			int minRawValue = 0;
			if (((MainApp)getActivity().getApplication()).hasMemoryAbove1G()) {
				maxRawValue = getResources().getInteger(R.integer.htc_ram_max_used_idle_frac_above_1g_max);
				minRawValue = getResources().getInteger(R.integer.htc_ram_max_used_idle_frac_above_1g_min);
			} else {
				maxRawValue = getResources().getInteger(R.integer.htc_ram_max_used_idle_frac_below_1g_max);
				minRawValue = getResources().getInteger(R.integer.htc_ram_max_used_idle_frac_below_1g_min);
			}
			setMaxRawValue(maxRawValue);
			setMinRawValue(minRawValue);
			setMaxProgress(maxRawValue - minRawValue);
			
			return super.onCreateDialog(savedInstanceState);
		}
	}
	
	public static class LogFlagsDialog extends MultiChoiceDialogFragment {
		public static void show(FragmentManager fragmentManager, PrefsListItemWrapper item) {
			setItem(item);
			new LogFlagsDialog().show(fragmentManager, "LogFlagsDialog");
		}
		
		@Override
		public Dialog onCreateDialog(Bundle savedInstanceState) {
			items = getResources().getStringArray(R.array.prefs_client_log_flags);
			checkedItems = new boolean[items.length];
			//TODO fill value to checkedItems
			
			return super.onCreateDialog(savedInstanceState);
		}

		@Override
		protected void onPositiveButtonClick(DialogInterface dialog, int which) {
			SparseBooleanArray itemPos = ((HtcAlertDialog) dialog).getListView().getCheckedItemPositions();
			for (int i = 0; i < itemPos.size(); ++i) {
				checkedItems[itemPos.keyAt(i)] = itemPos.valueAt(i);
			}
			
			ArrayList<String> selectedOptions = new ArrayList<String>();
			for (int i = 0 ; i < items.length ; ++i) {
				if(checkedItems[i]) {
					selectedOptions.add(items[i]);
				}
			}
			if(Logging.DEBUG) Log.d(Logging.TAG, selectedOptions.size() + " log flags selected");
			new SetCcConfigAsync().execute(PrefsFragment.currentFragment.formatOptionsToCcConfig(selectedOptions));
		}
	}
}
