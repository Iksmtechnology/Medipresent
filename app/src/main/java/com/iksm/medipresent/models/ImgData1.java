package com.iksm.medipresent.models;

import android.net.Uri;

public class ImgData1 {
    Uri uri;

    public ImgData1() {
    }

    public ImgData1(Uri uri) {
        this.uri = uri;
    }

    public Uri getUri() {
        return uri;
    }

    public void setUri(Uri uri) {
        this.uri = uri;
    }
}
