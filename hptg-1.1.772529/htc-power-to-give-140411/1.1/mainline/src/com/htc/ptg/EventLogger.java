/********************************************************************************
 (C) 2014 HTC Corporation. All rights reserved.  
 HTC Power To Give is created by HTC Corporation, based upon BOINC, which is 
 copyright (C) 2003-2014 University of California and distributed under the 
 Lesser General Public License ("LGPL"), whose terms apply to use of this source code.
 ******************************************************************************/

package com.htc.ptg;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import android.os.AsyncTask;
import android.os.RemoteException;
import android.util.Log;

import com.htc.ptg.client.IMonitor;
import com.htc.ptg.rpc.Message;
import com.htc.ptg.utils.Logging;

public class EventLogger {
	
	private Integer pastMsgsLoadingRange = 50; // amount messages loaded when end of list is reached
	public Integer	mostRecentSeqNo = 0;
	
	public void DumpEventLogs(IMonitor monitor) {
		if (monitor == null) return;
		
		if (mostRecentSeqNo == 0) {
			// Dump past client messages for the first time
			new RetrievePastClientMsgs().execute(monitor);
		} else {
			// Dump recent updated client messages
			new RetrieveRecentClientMsgs().execute(monitor);
		}
	}
	
	private final class RetrieveRecentClientMsgs extends AsyncTask<IMonitor,Void,ArrayList<Message>> {
		
		@Override
		protected void onPreExecute() {
		}
		
		@Override
		protected ArrayList<Message> doInBackground(IMonitor... params) {
			try {
				// Get recent updated client messages which are newer than the last update sequence number. 
				return (ArrayList<Message>)(params[0].getMessages(mostRecentSeqNo));
			} catch (RemoteException e) {
				e.printStackTrace();
				return new ArrayList<Message>();
			} 
		}

		@Override
		protected void onPostExecute(ArrayList<Message> result) {
			// back in UI thread
			
			writeLogs(result);
		}
	}
	
	private final class RetrievePastClientMsgs extends AsyncTask<IMonitor,Void,List<Message>> {
		
		//private int mostRecentSeqNo = 0; // most recent (highest) seqNo
		private int pastSeqNo = -1; // oldest (lowest) seqNo currently loaded to GUI
		//private int lastclientLogDataListIndex = 0; // index of last element (oldest message) in clientLogData

		@Override
		protected void onPreExecute() {
		}
		
		@Override
		protected List<Message> doInBackground(IMonitor... params) {
			if(Logging.DEBUG) Log.d("RetrievePastMsgs", "calling monitor with: " + pastSeqNo + " / " + pastMsgsLoadingRange);
			try {
				return params[0].getEventLogMessages(pastSeqNo, pastMsgsLoadingRange);
			} catch (RemoteException e) {
				e.printStackTrace();
				return new ArrayList<Message>();
			} 
		}

		@Override
		protected void onPostExecute(List<Message> result) {
			// back in UI thread
			
			writeLogs(result);
		}
	}
	
	// appends older messages to data list
	private void writeLogs(List<Message> tmpA) {
		if (tmpA == null) return;
		// Append old messages to the event log
		try {
			// Update the last update sequence number. 
			if (tmpA.size() > 0)
				mostRecentSeqNo = tmpA.get(tmpA.size() - 1).seqno;
				
			for (Message m : tmpA) {	
		        if(Logging.DEBUG) Log.d(Logging.TAG, "[PTG][EVENTLOG] " + new Date(m.timestamp*1000).toString() + "|" + m.project + "|" + m.body); 
			}
		} catch (Exception e) {} //IndexOutOfBoundException
	}
}
