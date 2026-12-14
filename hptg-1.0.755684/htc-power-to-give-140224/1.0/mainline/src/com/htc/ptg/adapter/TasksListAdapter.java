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

import java.sql.Date;
import java.util.ArrayList;
import com.htc.ptg.BOINCActivity;
import com.htc.ptg.R;
import com.htc.ptg.TasksFragment.TaskData;
import com.htc.ptg.rpc.RpcClient;
import com.htc.ptg.utils.*;
import com.htc.sense.widget.HtcIconButton;
import com.htc.sense.widget.HtcProgressBar;
import com.htc.sense.widget.HtcRimButton;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.text.format.DateFormat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

public class TasksListAdapter extends ArrayAdapter<TaskData>{
	private ArrayList<TaskData> entries;
	private Activity activity;

	public TasksListAdapter(Activity a, int textViewResourceId, ArrayList<TaskData> entries) {
		super(a, textViewResourceId, entries);
		this.entries = entries;
		this.activity = a;
	}

	@Override
	public View getView(int position, View convertView, ViewGroup parent) {

		TaskData listItem = entries.get(position);

		View v = convertView;
		// setup new view, if:
		// - view is null, has not been here before
		// - view has different id
		Boolean setup = false;
		if(v == null) setup = true;
		else {
			String viewId = (String)v.getTag();
			if(!listItem.id.equals(viewId)) setup = true;
		}
		
		if(setup){
			LayoutInflater vi = (LayoutInflater)activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE);
			v = vi.inflate(R.layout.tasks_layout_listitem, null);
			v.setTag(listItem.id);
		}
		
		HtcProgressBar pb = (HtcProgressBar) v.findViewById(R.id.progressBar);
		TextView header = (TextView) v.findViewById(R.id.taskHeader);
		TextView status = (TextView) v.findViewById(R.id.taskStatus);
		TextView time = (TextView) v.findViewById(R.id.taskTime);
		TextView statusPercentage = (TextView) v.findViewById(R.id.taskStatusPercentage);
		
		// --- set up view elements that are independent of "active" and "expanded" state
		String headerT = listItem.result.app.getName();
		header.setText(headerT);
		
		// set project name
		String tempProjectName = listItem.result.project_url;
		if(listItem.result.project != null) {
			tempProjectName = listItem.result.project.getName();
			if(listItem.result.project_suspended_via_gui) {
				tempProjectName = tempProjectName + " " + getContext().getString(R.string.tasks_header_project_paused);
			}
		}
		((TextView) v.findViewById(R.id.projectName)).setText(tempProjectName);
		
		// status text
		String statusT = determineStatusText(listItem);
		status.setText(statusT);
		if(listItem.result.state == BOINCDefs.RESULT_ABORTED ||
				listItem.result.state == BOINCDefs.RESULT_COMPUTE_ERROR ||
				listItem.result.state == BOINCDefs.RESULT_FILES_DOWNLOADING ||
				listItem.result.state == BOINCDefs.RESULT_FILES_UPLOADED ||
				listItem.result.state == BOINCDefs.RESULT_FILES_UPLOADING ||
				listItem.result.state == BOINCDefs.RESULT_READY_TO_REPORT ||
				listItem.result.state == BOINCDefs.RESULT_UPLOAD_FAILED)
			statusPercentage.setVisibility(View.GONE);
		else {
			statusPercentage.setVisibility(View.VISIBLE);
			statusPercentage.setText(String.format(" - %.1f", listItem.result.fraction_done * 100) + "%");
		}
		// --- end of independent view elements
		
		// progress bar: show when task active or expanded
		// result and process state are overlapping, e.g. PROCESS_EXECUTING and RESULT_FILES_DOWNLOADING
		// therefore check also whether task is active
		Boolean active = (listItem.isTaskActive() && listItem.determineState() == BOINCDefs.PROCESS_EXECUTING);
		if (active || listItem.expanded) {
			pb.setVisibility(View.VISIBLE);
			pb.setIndeterminate(false);
			pb.setProgress(Math.round(listItem.result.fraction_done * pb.getMax()));
		} else {
			pb.setVisibility(View.GONE);
		}
		
		// expansion
		FrameLayout taskCommandWrapper = (FrameLayout) v.findViewById(R.id.taskCommandWrapper);
		LinearLayout taskDetailWrapper = (LinearLayout) v.findViewById(R.id.taskDetailWrapper);
		HtcIconButton expansionMark = (HtcIconButton) v.findViewById(R.id.expansionMark);
		if(!listItem.expanded) {
			// view is collapsed
			taskCommandWrapper.setVisibility(View.GONE);
			taskDetailWrapper.setVisibility(View.GONE);
			expansionMark.setIconResource(R.drawable.common_view_more_rest);
			expansionMark.setColorOn(false);
		} else {
			// view is expanded
			taskCommandWrapper.setVisibility(View.VISIBLE);
			taskDetailWrapper.setVisibility(View.VISIBLE);
			expansionMark.setIconResource(R.drawable.common_view_more_on);
			expansionMark.setColorOn(true);
			
			// elapsed time
			int elapsedTime;
			// show time depending whether task is active or not
			if(listItem.result.active_task) elapsedTime = (int)listItem.result.elapsed_time; //is 0 when task finished
			else elapsedTime = (int) listItem.result.final_elapsed_time;
			time.setText(String.format("%02d:%02d:%02d", elapsedTime/3600, (elapsedTime/60)%60, elapsedTime%60));
			
			// set deadline
			String deadline = (String) DateFormat.format("E d MMM yyyy hh:mm:ss aa", new Date(listItem.result.report_deadline*1000));
			((TextView) v.findViewById(R.id.deadline)).setText(deadline);
			// set application friendly name
			if(listItem.result.app != null) {
				((TextView) v.findViewById(R.id.taskName)).setText(listItem.result.name);
			}
			
			// buttons
			HtcRimButton suspendResumeTaskButton = (HtcRimButton) v.findViewById(R.id.suspendResumeTask);
			HtcRimButton abortTaskButton = (HtcRimButton) v.findViewById(R.id.abortTask);
			if(listItem.determineState() == BOINCDefs.PROCESS_ABORTED) { //dont show buttons for aborted task
				taskCommandWrapper.setVisibility(View.GONE);
			} else {
				if (listItem.nextState == -1) { // not waiting for new state
					suspendResumeTaskButton.setOnClickListener(listItem.iconClickListener);

					abortTaskButton.setVisibility(View.VISIBLE);
					abortTaskButton.setOnClickListener(listItem.iconClickListener);
					abortTaskButton.setTag(RpcClient.RESULT_ABORT); // tag to specify operation triggered in onClickListener
					abortTaskButton.setText(R.string.tasks_cmd_delete_task);
					
					((ProgressBar)v.findViewById(R.id.request_progressBar)).setVisibility(View.GONE);

					// checking what suspendResume button should be shown
					if(listItem.result.suspended_via_gui) { // show play
						suspendResumeTaskButton.setVisibility(View.VISIBLE);
						suspendResumeTaskButton.setTag(RpcClient.RESULT_RESUME); // tag to specify operation triggered in onClickListener
						suspendResumeTaskButton.setText(R.string.tasks_cmd_resume_task);

					} else if (listItem.determineState() == BOINCDefs.PROCESS_EXECUTING){ // show pause
						suspendResumeTaskButton.setVisibility(View.VISIBLE);
						suspendResumeTaskButton.setTag(RpcClient.RESULT_SUSPEND); // tag to specify operation triggered in onClickListener
						suspendResumeTaskButton.setText(R.string.tasks_cmd_pause_task);

					} else { // show nothing
						suspendResumeTaskButton.setVisibility(View.INVISIBLE);
					}
				} else {
					// waiting for a new state
					suspendResumeTaskButton.setVisibility(View.INVISIBLE);
					abortTaskButton.setVisibility(View.INVISIBLE);
					((ProgressBar)v.findViewById(R.id.request_progressBar)).setVisibility(View.VISIBLE);
				}
			}
		}

		return v;
	}
	
	private Bitmap getIcon(int position) {
		// try to get current client status from monitor
		//ClientStatus status;
		try{
			//status  = Monitor.getClientStatus();
			return BOINCActivity.monitor.getProjectIcon(entries.get(position).result.project_url);
		} catch (Exception e){
			if(Logging.WARNING) Log.w(Logging.TAG,"TasksListAdapter: Could not load data, clientStatus not initialized.");
			return null;
		}
		//return status.getProjectIcon(entries.get(position).result.project_url);
	}

	private String determineStatusText(TaskData tmp) {
		
		//read status
		Integer status = tmp.determineState();
		//if(Logging.DEBUG) Log.d(Logging.TAG,"determineStatusText for status: " + status);
		
		// custom state
		if(status == BOINCDefs.RESULT_SUSPENDED_VIA_GUI) return activity.getString(R.string.tasks_custom_suspended_via_gui);
		if(status == BOINCDefs.RESULT_PROJECT_SUSPENDED) return activity.getString(R.string.tasks_custom_project_suspended_via_gui);
		if(status == BOINCDefs.RESULT_READY_TO_REPORT) return activity.getString(R.string.tasks_custom_ready_to_report);
		
		//active state
		if(tmp.result.active_task) {
			switch(status) {
			case BOINCDefs.PROCESS_UNINITIALIZED:
				return activity.getString(R.string.tasks_active_uninitialized);
			case BOINCDefs.PROCESS_EXECUTING:
				return activity.getString(R.string.tasks_active_executing);
			case BOINCDefs.PROCESS_ABORT_PENDING:
				return activity.getString(R.string.tasks_active_abort_pending);
			case BOINCDefs.PROCESS_QUIT_PENDING:
				return activity.getString(R.string.tasks_active_quit_pending);
			case BOINCDefs.PROCESS_SUSPENDED:
				return activity.getString(R.string.tasks_active_suspended);
			default:
				if(Logging.WARNING) Log.w(Logging.TAG,"determineStatusText could not map: " + tmp.determineState());
				return "";
			}
		} else { 
			// passive state
			switch(status) {
			case BOINCDefs.RESULT_NEW:
				return activity.getString(R.string.tasks_result_new);
			case BOINCDefs.RESULT_FILES_DOWNLOADING:
				return activity.getString(R.string.tasks_result_files_downloading);
			case BOINCDefs.RESULT_FILES_DOWNLOADED:
				return activity.getString(R.string.tasks_result_files_downloaded);
			case BOINCDefs.RESULT_COMPUTE_ERROR:
				return activity.getString(R.string.tasks_result_compute_error);
			case BOINCDefs.RESULT_FILES_UPLOADING:
				return activity.getString(R.string.tasks_result_files_uploading);
			case BOINCDefs.RESULT_FILES_UPLOADED:
				return activity.getString(R.string.tasks_result_files_uploaded);
			case BOINCDefs.RESULT_ABORTED:
				return activity.getString(R.string.tasks_result_aborted);
			case BOINCDefs.RESULT_UPLOAD_FAILED:
				return activity.getString(R.string.tasks_result_upload_failed);
			default:
				if(Logging.WARNING) Log.w(Logging.TAG,"determineStatusText could not map: " + tmp.determineState());
				return "";
			}
		}
	}
}
