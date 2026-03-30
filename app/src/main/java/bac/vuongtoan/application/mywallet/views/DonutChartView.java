package bac.vuongtoan.application.mywallet.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import java.util.List;

public class DonutChartView extends View {
    private List<PieSlice> slices;
    private Paint paint;
    private Paint holePaint;
    private RectF rectF;
    private float holeRadiusRatio = 0.55f;

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.FILL);
        
        holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        holePaint.setStyle(Paint.Style.FILL);
        holePaint.setColor(Color.WHITE); // Phù hợp với màu nền CardView

        rectF = new RectF();
    }

    public void setSlices(List<PieSlice> slices) {
        this.slices = slices;
        invalidate(); // Vẽ lại
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        
        float width = getWidth();
        float height = getHeight();
        float size = Math.min(width, height) - 20; 
        
        float left = (width - size) / 2;
        float top = (height - size) / 2;
        rectF.set(left, top, left + size, top + size);
        
        if (slices == null || slices.isEmpty()) {
            paint.setColor(Color.parseColor("#E0E0E0"));
            canvas.drawArc(rectF, 0, 360, true, paint);
            canvas.drawCircle(width / 2, height / 2, (size / 2) * holeRadiusRatio, holePaint);
            return;
        }

        float totalValue = 0;
        for (PieSlice slice : slices) totalValue += slice.value;

        float startAngle = -90; // Bắt đầu từ trục Y (hướng 12 giờ)
        for (PieSlice slice : slices) {
            float sweepAngle = (slice.value / totalValue) * 360f;
            paint.setColor(slice.color);
            canvas.drawArc(rectF, startAngle, sweepAngle, true, paint);
            startAngle += sweepAngle;
        }
        
        // Vẽ phần lỗ tròn ở giữa (Donut hole)
        canvas.drawCircle(width / 2, height / 2, (size / 2) * holeRadiusRatio, holePaint);
    }

    public static class PieSlice {
        public String name;
        public float value;
        public int color;
        public PieSlice(String name, float value, int color) {
            this.name = name; this.value = value; this.color = color;
        }
    }
}
