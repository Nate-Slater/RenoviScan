package com.roaringbear.renovision;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.ImageFormat;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.media.ExifInterface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.util.List;

/** Live camera view with the selected floor finish and draggable corner mapping. */
public final class LiveCameraActivity extends Activity implements SurfaceHolder.Callback {
    private static final int REQUEST_CAMERA = 51;

    private ProjectStore project;
    private Material material;
    private FloorPreviewView preview;
    private SurfaceView surfaceView;
    private SurfaceHolder holder;
    private Camera camera;
    private int cameraId = -1;
    private int sensorOrientation = 90;
    private boolean surfaceReady;
    private boolean capturing;
    private TextView opacityLabel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        project = ProjectStore.load(this);
        material = project.material();
        buildUi();
        if (checkSelfPermission(Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            startPreviewIfReady();
        } else {
            requestPermissions(new String[]{Manifest.permission.CAMERA}, REQUEST_CAMERA);
        }
    }

    private void buildUi() {
        LinearLayout content = Ui.content(this);
        LinearLayout top = Ui.row(this);
        Button back = Ui.button(this, "‹", false);
        back.setTextSize(24);
        back.setContentDescription("Back to home");
        back.setOnClickListener(v -> finish());
        top.addView(back, new LinearLayout.LayoutParams(Ui.dp(this, 50), Ui.dp(this, 50)));
        LinearLayout titleGroup = new LinearLayout(this);
        titleGroup.setOrientation(LinearLayout.VERTICAL);
        titleGroup.setPadding(Ui.dp(this, 14), 0, 0, 0);
        titleGroup.addView(Ui.label(this, "Live preview"));
        titleGroup.addView(Ui.heading(this, "Aim at your floor"));
        top.addView(titleGroup);
        content.addView(top);

        preview = new FloorPreviewView(this, material, project.corners);
        preview.setCameraMode(true);
        preview.setOpacity(project.opacity);

        FrameLayout frame = new FrameLayout(this);
        frame.setBackgroundColor(getColor(R.color.ink));
        frame.setClipToOutline(true);
        surfaceView = new SurfaceView(this);
        holder = surfaceView.getHolder();
        holder.addCallback(this);
        frame.addView(surfaceView, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        frame.addView(preview, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        frameParams.setMargins(0, Ui.dp(this, 14), 0, Ui.dp(this, 10));
        content.addView(frame, frameParams);

        TextView instructions = Ui.body(this,
                "Point the camera at the floor, drag handles 1–4 to the corners, then capture the view.");
        instructions.setTextSize(13);
        content.addView(instructions);

        LinearLayout controls = Ui.card(this);
        Spinner spinner = new Spinner(this);
        spinner.setPadding(0, Ui.dp(this, 4), 0, Ui.dp(this, 8));
        ArrayAdapter<Material> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, MaterialCatalog.all());
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        spinner.setSelection(MaterialCatalog.all().indexOf(material));
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                material = MaterialCatalog.all().get(position);
                preview.setMaterial(material);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
        controls.addView(spinner);

        opacityLabel = Ui.label(this, "Finish opacity · " + project.opacity + "%");
        controls.addView(opacityLabel);
        SeekBar seek = new SeekBar(this);
        seek.setMax(80);
        seek.setProgress(project.opacity - 20);
        seek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                project.opacity = progress + 20;
                opacityLabel.setText("Finish opacity · " + project.opacity + "%");
                preview.setOpacity(project.opacity);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });
        controls.addView(seek);

        Button capture = Ui.button(this, "Capture this floor view", true);
        capture.setOnClickListener(v -> captureFrame());
        Ui.margins(capture, this, 0, 8, 0, 0);
        controls.addView(capture);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        controlsParams.setMargins(0, Ui.dp(this, 4), 0, 0);
        content.addView(controls, controlsParams);
        setContentView(content);
    }

    private void startPreviewIfReady() {
        if (!surfaceReady || camera != null || holder == null
                || checkSelfPermission(Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) return;
        try {
            cameraId = findBackCamera();
            camera = Camera.open(cameraId);
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(cameraId, info);
            sensorOrientation = info.orientation;
            camera.setDisplayOrientation(previewDisplayOrientation(info));
            Camera.Parameters parameters = camera.getParameters();
            Camera.Size size = choosePreviewSize(parameters);
            parameters.setPreviewSize(size.width, size.height);
            List<String> focusModes = parameters.getSupportedFocusModes();
            if (focusModes != null) {
                if (focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE)) {
                    parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
                } else if (focusModes.contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO)) {
                    parameters.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_VIDEO);
                }
            }
            camera.setParameters(parameters);
            holder.setFixedSize(size.width, size.height);
            camera.setPreviewDisplay(holder);
            camera.startPreview();
        } catch (Exception e) {
            releaseCamera();
            Toast.makeText(this, "Could not start the camera. Try Take a photo instead.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private int findBackCamera() {
        int count = Camera.getNumberOfCameras();
        for (int i = 0; i < count; i++) {
            Camera.CameraInfo info = new Camera.CameraInfo();
            Camera.getCameraInfo(i, info);
            if (info.facing == Camera.CameraInfo.CAMERA_FACING_BACK) return i;
        }
        return count > 0 ? 0 : -1;
    }

    private int previewDisplayOrientation(Camera.CameraInfo info) {
        int rotation = getWindowManager().getDefaultDisplay().getRotation();
        int degrees;
        switch (rotation) {
            case Surface.ROTATION_90: degrees = 90; break;
            case Surface.ROTATION_180: degrees = 180; break;
            case Surface.ROTATION_270: degrees = 270; break;
            default: degrees = 0; break;
        }
        if (info.facing == Camera.CameraInfo.CAMERA_FACING_FRONT) {
            return (info.orientation + degrees) % 360;
        }
        return (info.orientation - degrees + 360) % 360;
    }

    private Camera.Size choosePreviewSize(Camera.Parameters parameters) {
        List<Camera.Size> sizes = parameters.getSupportedPreviewSizes();
        if (sizes == null || sizes.isEmpty()) {
            return parameters.getPreviewSize();
        }
        int viewWidth = preview.getWidth() > 0 ? preview.getWidth() : getResources().getDisplayMetrics().widthPixels;
        int viewHeight = preview.getHeight() > 0 ? preview.getHeight() : getResources().getDisplayMetrics().heightPixels;
        double target = viewWidth / (double) Math.max(1, viewHeight);
        Camera.Size best = sizes.get(0);
        double bestScore = Double.MAX_VALUE;
        for (Camera.Size size : sizes) {
            double aspect = size.width / (double) size.height;
            double score = Math.abs(aspect - target) * 20
                    + Math.abs(size.width * size.height - 1280 * 720) / 2000000.0;
            if (score < bestScore) {
                bestScore = score;
                best = size;
            }
        }
        return best;
    }

    private void captureFrame() {
        if (camera == null || capturing) {
            if (!capturing) Toast.makeText(this, "Camera is not ready yet.", Toast.LENGTH_SHORT).show();
            return;
        }
        capturing = true;
        try {
            camera.takePicture(null, null, (data, source) -> saveCapture(data));
        } catch (Exception e) {
            capturing = false;
            Toast.makeText(this, "Could not capture the view. Try again.", Toast.LENGTH_LONG).show();
        }
    }

    private void saveCapture(byte[] data) {
        try {
            File directory = new File(getFilesDir(), "photos");
            if (!directory.exists() && !directory.mkdirs()) {
                throw new java.io.IOException("Could not create photo storage");
            }
            File file = new File(directory, "current-room.jpg");
            File temporary = new File(directory, "live-capture.tmp");
            try (FileOutputStream out = new FileOutputStream(temporary)) {
                out.write(data);
                out.flush();
            }
            if (!temporary.renameTo(file)) {
                if (!file.delete() || !temporary.renameTo(file)) {
                    temporary.delete();
                    throw new java.io.IOException("Could not save capture");
                }
            }
            try {
                ExifInterface exif = new ExifInterface(file.getAbsolutePath());
                int orientation = ExifInterface.ORIENTATION_NORMAL;
                if (sensorOrientation == 90) orientation = ExifInterface.ORIENTATION_ROTATE_90;
                else if (sensorOrientation == 180) orientation = ExifInterface.ORIENTATION_ROTATE_180;
                else if (sensorOrientation == 270) orientation = ExifInterface.ORIENTATION_ROTATE_270;
                exif.setAttribute(ExifInterface.TAG_ORIENTATION, Integer.toString(orientation));
                exif.saveAttributes();
            } catch (Exception ignored) {
                // The image still opens without an EXIF block.
            }
            project.photoPath = file.getAbsolutePath();
            project.captureUri = "";
            if (!material.id.equals(project.materialId)) {
                project.price = material.defaultPrice;
            }
            project.materialId = material.id;
            project.corners = preview.normalizedCorners();
            project.save(this);
            startActivity(new android.content.Intent(this, DesignActivity.class));
            finish();
        } catch (Exception e) {
            capturing = false;
            Toast.makeText(this, "Could not save the captured view.", Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_CAMERA && grantResults.length > 0
                && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startPreviewIfReady();
        } else if (requestCode == REQUEST_CAMERA) {
            Toast.makeText(this, "Camera access is off. You can still choose an existing photo.",
                    Toast.LENGTH_LONG).show();
        }
    }

    private void releaseCamera() {
        if (camera != null) {
            try {
                camera.stopPreview();
            } catch (Exception ignored) {}
            try {
                camera.release();
            } catch (Exception ignored) {}
            camera = null;
        }
    }

    @Override
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        surfaceReady = true;
        startPreviewIfReady();
    }

    @Override
    public void surfaceChanged(SurfaceHolder surfaceHolder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        surfaceReady = false;
        releaseCamera();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (surfaceReady && camera == null) startPreviewIfReady();
    }

    @Override
    protected void onPause() {
        super.onPause();
        releaseCamera();
    }
}
