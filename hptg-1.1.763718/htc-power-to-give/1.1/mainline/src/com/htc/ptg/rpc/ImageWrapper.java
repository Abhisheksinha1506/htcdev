/********************************************************************************
 (C) 2014 HTC Corporation. All rights reserved.  
 HTC Power To Give is created by HTC Corporation, based upon BOINC, which is 
 copyright (C) 2003-2014 University of California and distributed under the 
 Lesser General Public License ("LGPL"), whose terms apply to use of this source code.
 ******************************************************************************/

package com.htc.ptg.rpc;

import android.graphics.Bitmap;
import android.os.Parcel;
import android.os.Parcelable;

public class ImageWrapper implements Parcelable{
	public Bitmap image;
	public String projectName;
	public String path;
	public ImageWrapper(Bitmap image, String projectName, String path) {
		this.image = image;
		this.projectName = projectName;
		this.path = path;
	}
	@Override
	public int describeContents() {
		// TODO Auto-generated method stub
		return 0;
	}
	@Override
	public void writeToParcel(Parcel dest, int arg1) {
		dest.writeValue(image);
		dest.writeString(projectName);
		dest.writeString(path);
	}
	
	public static final Parcelable.Creator<ImageWrapper> CREATOR = new Parcelable.Creator<ImageWrapper>() {
		public ImageWrapper createFromParcel(Parcel in) {
		    return new ImageWrapper((Bitmap)in.readValue(Bitmap.class.getClassLoader()), in.readString(), in.readString());
		}
		public ImageWrapper[] newArray(int size) {
		    return new ImageWrapper[size];
		}
	};
	
}