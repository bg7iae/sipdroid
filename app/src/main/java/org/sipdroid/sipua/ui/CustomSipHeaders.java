/*
 * Copyright (C) 2009 The Sipdroid Open Source Project
 * 
 * This file is part of Sipdroid (http://www.sipdroid.org)
 * 
 * Sipdroid is free software; you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation; either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This source code is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with this source code; if not, write to the Free Software
 * Foundation, Inc., 59 Temple Place, Suite 330, Boston, MA  02111-1307  USA
 */

package org.sipdroid.sipua.ui;

import android.content.Context;
import android.content.SharedPreferences;
import android.preference.PreferenceManager;

import org.zoolu.sip.header.Header;
import org.zoolu.sip.message.Message;

import java.util.ArrayList;
import java.util.List;

public class CustomSipHeaders {

    private static CustomSipHeaders instance;
    private final List<Header> customHeaders;

    private CustomSipHeaders() {
        customHeaders = new ArrayList<Header>();
    }

    public static synchronized CustomSipHeaders getInstance() {
        if (instance == null) {
            instance = new CustomSipHeaders();
        }
        return instance;
    }

    public synchronized void parseHeaders(String headersText) {
        customHeaders.clear();

        if (headersText == null || headersText.trim().isEmpty()) {
            return;
        }

        String[] lines = headersText.split("\\r?\\n");
        for (String line : lines) {
            if (line == null) {
                continue;
            }
            line = line.trim();
            if (line.isEmpty() || !line.contains(":")) {
                continue;
            }

            int colonIndex = line.indexOf(":");
            if (colonIndex <= 0 || colonIndex == line.length() - 1) {
                continue;
            }

            String headerName = line.substring(0, colonIndex).trim();
            String headerValue = line.substring(colonIndex + 1).trim();

            if (!headerName.isEmpty() && !headerValue.isEmpty()) {
                customHeaders.add(new Header(headerName, headerValue));
            }
        }
    }

    public void loadFromPreferences(Context context) {
        if (context == null) {
            return;
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(context);
        parseHeaders(prefs.getString(Settings.PREF_CUSTOM_HEADERS, Settings.DEFAULT_CUSTOM_HEADERS));
    }

    public synchronized boolean hasCustomHeaders() {
        return !customHeaders.isEmpty();
    }

    public synchronized List<Header> getCustomHeaders() {
        return new ArrayList<Header>(customHeaders);
    }

    public synchronized void clearHeaders() {
        customHeaders.clear();
    }

    public void applyTo(Message message) {
        if (message == null) {
            return;
        }

        List<Header> snapshot;
        synchronized (this) {
            if (customHeaders.isEmpty()) {
                return;
            }
            snapshot = new ArrayList<Header>(customHeaders);
        }

        for (Header header : snapshot) {
            message.addHeader(new Header(header), false);
        }
    }
}
