/*
 * Copyright (c) 2026 OMEGA Song (أوميجا سونج). All rights reserved.
 * This file is part of Lampo Note (لامبو نوت), proprietary software.
 * Copying, modification or distribution without written permission is prohibited.
 * See the LICENSE file in the repository root. Contact: omegasong9@gmail.com
 */

import android.os.SystemClock;
import android.view.InputDevice;
import android.view.MotionEvent;
import java.lang.reflect.Method;

/** Emulator evidence helper. Injects two real touch pointers as the adb shell. */
public class StickerTouch {
    static Object manager;
    static Method inject;
    static long down;
    static void event(int action, float cx, float cy, float radius, float angle, int count) throws Exception {
        MotionEvent.PointerProperties[] p = new MotionEvent.PointerProperties[count];
        MotionEvent.PointerCoords[] c = new MotionEvent.PointerCoords[count];
        for (int i=0; i<count; i++) {
            p[i] = new MotionEvent.PointerProperties(); p[i].id=i; p[i].toolType=MotionEvent.TOOL_TYPE_FINGER;
            c[i] = new MotionEvent.PointerCoords();
            double a = angle + i * Math.PI;
            c[i].x=cx+(float)Math.cos(a)*radius; c[i].y=cy+(float)Math.sin(a)*radius;
            c[i].pressure=1; c[i].size=1;
        }
        MotionEvent e=MotionEvent.obtain(down,SystemClock.uptimeMillis(),action,count,p,c,0,0,1,1,0,0,InputDevice.SOURCE_TOUCHSCREEN,0);
        inject.invoke(manager,e,2); e.recycle();
    }
    public static void main(String[] args) throws Exception {
        Class<?> cls=Class.forName("android.hardware.input.InputManager");
        manager=cls.getMethod("getInstance").invoke(null);
        inject=cls.getMethod("injectInputEvent",Class.forName("android.view.InputEvent"),int.class);
        float x=Float.parseFloat(args[0]), y=Float.parseFloat(args[1]);
        down=SystemClock.uptimeMillis();
        event(MotionEvent.ACTION_DOWN,x,y,22,0,1);
        event(MotionEvent.ACTION_POINTER_DOWN | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),x,y,22,0,2);
        for(int i=1;i<=40;i++) {
            event(MotionEvent.ACTION_MOVE,x,y,22+i*1.1f,i*(float)Math.PI/100,2);
            Thread.sleep(30);
        }
        event(MotionEvent.ACTION_POINTER_UP | (1 << MotionEvent.ACTION_POINTER_INDEX_SHIFT),x,y,66,40*(float)Math.PI/100,2);
        event(MotionEvent.ACTION_UP,x,y,66,40*(float)Math.PI/100,1);
    }
}
