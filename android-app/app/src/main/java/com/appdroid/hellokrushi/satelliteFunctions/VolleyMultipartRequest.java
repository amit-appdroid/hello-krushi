package com.appdroid.hellokrushi.satelliteFunctions;
import static io.reactivex.internal.util.ErrorMode.BOUNDARY;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkResponse;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.HttpHeaderParser;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.util.Map;

public class VolleyMultipartRequest extends Request<NetworkResponse> {

    private final Response.Listener<NetworkResponse> mListener;
    private final Response.ErrorListener mErrorListener;
    private final Map<String, String> mHeaders;
    private final Map<String, String> mParams;
    private final Map<String, DataPart> mDataPartParams;

    public VolleyMultipartRequest(int method, String url, Map<String, String> headers,
                                  Map<String, String> params, Map<String, DataPart> dataPartParams,
                                  Response.Listener<NetworkResponse> listener,
                                  Response.ErrorListener errorListener) {
        super(method, url, errorListener);
        this.mListener = listener;
        this.mErrorListener = errorListener;
        this.mHeaders = headers;
        this.mParams = params;
        this.mDataPartParams = dataPartParams;
    }

    @Override
    protected Map<String, String> getParams() throws AuthFailureError {
        return mParams;
    }

    @Override
    public Map<String, String> getHeaders() throws AuthFailureError {
        return (mHeaders != null) ? mHeaders : super.getHeaders();
    }

    @Override
    public String getBodyContentType() {
        return "multipart/form-data;boundary=" + BOUNDARY;
    }

    @Override
    public byte[] getBody() throws AuthFailureError {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        DataOutputStream dos = new DataOutputStream(bos);

        try {
            for (Map.Entry<String, String> entry : mParams.entrySet()) {
                writeString(dos, entry.getKey(), entry.getValue());
            }
            for (Map.Entry<String, DataPart> entry : mDataPartParams.entrySet()) {
                writeData(dos, entry.getKey(), entry.getValue());
            }

            dos.writeBytes("--" + BOUNDARY + "--\r\n");
            return bos.toByteArray();
        } catch (IOException e) {
            throw new AuthFailureError("Failed to encode multipart data", e);
        }
    }

    private void writeString(DataOutputStream dos, String name, String value) throws IOException {
        dos.writeBytes("--" + BOUNDARY + "\r\n");
        dos.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"\r\n\r\n");
        dos.writeBytes(value + "\r\n");
    }

    private void writeData(DataOutputStream dos, String name, DataPart value) throws IOException {
        dos.writeBytes("--" + BOUNDARY + "\r\n");
        dos.writeBytes("Content-Disposition: form-data; name=\"" + name + "\"; filename=\"" + value.getFileName() + "\"\r\n");
        dos.writeBytes("Content-Type: " + value.getType() + "\r\n\r\n");
        dos.write(value.getData());
        dos.writeBytes("\r\n");
    }

    @Override
    protected Response<NetworkResponse> parseNetworkResponse(NetworkResponse response) {
        return Response.success(response, HttpHeaderParser.parseCacheHeaders(response));
    }

    @Override
    protected void deliverResponse(NetworkResponse response) {
        mListener.onResponse(response);
    }

    @Override
    public void deliverError(VolleyError error) {
        mErrorListener.onErrorResponse(error);
    }

    public static class DataPart {
        private String fileName;
        private byte[] data;
        private String type;

        public DataPart(String fileName, byte[] data, String type) {
            this.fileName = fileName;
            this.data = data;
            this.type = type;
        }

        public String getFileName() {
            return fileName;
        }

        public byte[] getData() {
            return data;
        }

        public String getType() {
            return type;
        }
    }
}
