package com.trackit.view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/**
 * Resolution-independent, anti-aliased Lucide-inspired vector icons rendered via Graphics2D.
 * Eliminates OS emoji rendering inconsistencies and missing-glyph variation boxes.
 */
public final class IconFactory {

    public enum IconType {
        BRAND_LOGO,
        DASHBOARD,
        WALLET,
        ANALYTICS,
        BUDGET,
        RECURRING,
        EXPORT,
        USER,
        LOGOUT,
        PLUS,
        UNDO,
        FILTER,
        RESET,
        EDIT,
        DELETE,
        CALENDAR,
        CALENDAR_WEEK,
        HASH,
        ALERT,
        CHECK,
        SETTINGS,
        PAPERCLIP,
        ZOOM_IN,
        ZOOM_OUT
    }

    private IconFactory() {
    }

    /** Creates a crisp stroked vector icon of the given pixel size and foreground color. */
    public static Icon create(IconType type, int size, Color color) {
        return new VectorIcon(type, size, color, Math.max(1.4f, size / 11.5f));
    }

    /** Creates a squircle/rounded-square badged vector icon for stat cards and headers. */
    public static Icon createBadged(IconType type, int boxSize, int iconSize, Color fgColor, Color bgTint, int radius) {
        return new BadgedVectorIcon(type, boxSize, iconSize, fgColor, bgTint, radius);
    }

    private static void paintVector(Graphics2D g2, IconType type, double x, double y, double s, Color color, float strokeWidth) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Normalized 24x24 design grid mapped cleanly onto (x, y, s, s)
        AffineTransform old = g2.getTransform();
        g2.translate(x, y);
        g2.scale(s / 24.0, s / 24.0);
        g2.setStroke(new BasicStroke((float) (strokeWidth * 24.0 / s), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        switch (type) {
            case BRAND_LOGO: {
                // Emerald-style rounded ledger shield + ascending trend pulse
                g2.draw(new RoundRectangle2D.Double(3, 4, 18, 16, 4.5, 4.5));
                Path2D p = new Path2D.Double();
                p.moveTo(6.5, 14.5);
                p.lineTo(10.0, 10.8);
                p.lineTo(13.2, 13.0);
                p.lineTo(17.5, 8.5);
                g2.draw(p);
                Path2D arrow = new Path2D.Double();
                arrow.moveTo(14.5, 8.5);
                arrow.lineTo(17.5, 8.5);
                arrow.lineTo(17.5, 11.5);
                g2.draw(arrow);
                break;
            }
            case DASHBOARD: {
                g2.draw(new RoundRectangle2D.Double(3, 3, 7.5, 8.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(13.5, 3, 7.5, 5.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(13.5, 11.5, 7.5, 9.5, 2, 2));
                g2.draw(new RoundRectangle2D.Double(3, 14.5, 7.5, 6.5, 2, 2));
                break;
            }
            case WALLET: {
                g2.draw(new RoundRectangle2D.Double(3, 6, 18, 13, 3, 3));
                g2.draw(new Line2D.Double(3, 10.5, 21, 10.5));
                g2.fill(new Ellipse2D.Double(15.2, 13.6, 2.6, 2.6));
                break;
            }
            case ANALYTICS: {
                g2.draw(new Line2D.Double(4, 20, 20, 20));
                g2.draw(new Line2D.Double(7, 16, 7, 11));
                g2.draw(new Line2D.Double(12, 16, 12, 5));
                g2.draw(new Line2D.Double(17, 16, 17, 9));
                break;
            }
            case BUDGET: {
                // Clean target / concentric coins rings
                g2.draw(new Ellipse2D.Double(3.5, 3.5, 17, 17));
                g2.draw(new Ellipse2D.Double(7.8, 7.8, 8.4, 8.4));
                g2.fill(new Ellipse2D.Double(10.8, 10.8, 2.4, 2.4));
                break;
            }
            case RECURRING: {
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 25, 135, Arc2D.OPEN));
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 205, 135, Arc2D.OPEN));
                // Upper right arrowhead
                Path2D a1 = new Path2D.Double();
                a1.moveTo(16.8, 5.2);
                a1.lineTo(19.2, 8.2);
                a1.lineTo(15.8, 8.8);
                g2.draw(a1);
                // Lower left arrowhead
                Path2D a2 = new Path2D.Double();
                a2.moveTo(7.2, 18.8);
                a2.lineTo(4.8, 15.8);
                a2.lineTo(8.2, 15.2);
                g2.draw(a2);
                break;
            }
            case EXPORT: {
                Path2D doc = new Path2D.Double();
                doc.moveTo(14, 3);
                doc.lineTo(6, 3);
                doc.lineTo(6, 21);
                doc.lineTo(18, 21);
                doc.lineTo(18, 7);
                doc.closePath();
                g2.draw(doc);
                Path2D fold = new Path2D.Double();
                fold.moveTo(14, 3);
                fold.lineTo(14, 7);
                fold.lineTo(18, 7);
                g2.draw(fold);
                g2.draw(new Line2D.Double(12, 17, 12, 11));
                Path2D up = new Path2D.Double();
                up.moveTo(9.5, 13.5);
                up.lineTo(12, 11);
                up.lineTo(14.5, 13.5);
                g2.draw(up);
                break;
            }
            case USER: {
                g2.draw(new Ellipse2D.Double(8.5, 4, 7, 7));
                g2.draw(new Arc2D.Double(4.5, 14, 15, 11, 15, 150, Arc2D.OPEN));
                break;
            }
            case LOGOUT: {
                Path2D frame = new Path2D.Double();
                frame.moveTo(10, 4);
                frame.lineTo(5.5, 4);
                frame.lineTo(5.5, 20);
                frame.lineTo(10, 20);
                g2.draw(frame);
                g2.draw(new Line2D.Double(10, 12, 19.5, 12));
                Path2D arr = new Path2D.Double();
                arr.moveTo(16, 8.5);
                arr.lineTo(19.5, 12);
                arr.lineTo(16, 15.5);
                g2.draw(arr);
                break;
            }
            case PLUS: {
                g2.draw(new Line2D.Double(12, 5, 12, 19));
                g2.draw(new Line2D.Double(5, 12, 19, 12));
                break;
            }
            case UNDO: {
                g2.draw(new Arc2D.Double(5, 8, 14, 12, 0, 180, Arc2D.OPEN));
                Path2D arr = new Path2D.Double();
                arr.moveTo(8, 10.5);
                arr.lineTo(4.8, 13.5);
                arr.lineTo(8.5, 15.5);
                g2.draw(arr);
                break;
            }
            case FILTER: {
                // Clean 3-line filter sliders
                g2.draw(new Line2D.Double(3.5, 6.5, 20.5, 6.5));
                g2.draw(new Line2D.Double(6.5, 12, 17.5, 12));
                g2.draw(new Line2D.Double(9.5, 17.5, 14.5, 17.5));
                break;
            }
            case RESET: {
                g2.draw(new Arc2D.Double(4.5, 4.5, 15, 15, 45, 285, Arc2D.OPEN));
                Path2D arr = new Path2D.Double();
                arr.moveTo(15.5, 4.5);
                arr.lineTo(18.5, 7.8);
                arr.lineTo(14.5, 8.8);
                g2.draw(arr);
                break;
            }
            case EDIT: {
                Path2D pen = new Path2D.Double();
                pen.moveTo(16.5, 4.2);
                pen.lineTo(19.8, 7.5);
                pen.lineTo(8.2, 19.1);
                pen.lineTo(4.0, 20.0);
                pen.lineTo(4.9, 15.8);
                pen.closePath();
                g2.draw(pen);
                g2.draw(new Line2D.Double(14.0, 6.7, 17.3, 10.0));
                break;
            }
            case DELETE: {
                g2.draw(new Line2D.Double(4, 7, 20, 7));
                Path2D lid = new Path2D.Double();
                lid.moveTo(9, 7);
                lid.lineTo(9.7, 4.3);
                lid.lineTo(14.3, 4.3);
                lid.lineTo(15, 7);
                g2.draw(lid);
                Path2D can = new Path2D.Double();
                can.moveTo(6.5, 7);
                can.lineTo(7.4, 19.5);
                can.lineTo(16.6, 19.5);
                can.lineTo(17.5, 7);
                g2.draw(can);
                g2.draw(new Line2D.Double(10.2, 10.5, 10.2, 16));
                g2.draw(new Line2D.Double(13.8, 10.5, 13.8, 16));
                break;
            }
            case CALENDAR: {
                g2.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 2.5, 2.5));
                g2.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                g2.draw(new Line2D.Double(8, 3, 8, 6.5));
                g2.draw(new Line2D.Double(16, 3, 16, 6.5));
                g2.fill(new Ellipse2D.Double(10.8, 13.8, 2.4, 2.4));
                break;
            }
            case CALENDAR_WEEK: {
                g2.draw(new RoundRectangle2D.Double(3.5, 5, 17, 15.5, 2.5, 2.5));
                g2.draw(new Line2D.Double(3.5, 10, 20.5, 10));
                g2.draw(new Line2D.Double(8, 3, 8, 6.5));
                g2.draw(new Line2D.Double(16, 3, 16, 6.5));
                g2.draw(new Line2D.Double(7.5, 14.5, 16.5, 14.5));
                break;
            }
            case HASH: {
                g2.draw(new Line2D.Double(5, 9, 19, 9));
                g2.draw(new Line2D.Double(5, 15, 19, 15));
                g2.draw(new Line2D.Double(10, 4.5, 8.2, 19.5));
                g2.draw(new Line2D.Double(15.8, 4.5, 14, 19.5));
                break;
            }
            case ALERT: {
                Path2D tri = new Path2D.Double();
                tri.moveTo(12, 3.8);
                tri.lineTo(20.5, 19.2);
                tri.lineTo(3.5, 19.2);
                tri.closePath();
                g2.draw(tri);
                g2.draw(new Line2D.Double(12, 9.5, 12, 13.8));
                g2.fill(new Ellipse2D.Double(11.0, 16.0, 2.0, 2.0));
                break;
            }
            case CHECK: {
                Path2D chk = new Path2D.Double();
                chk.moveTo(5, 12.5);
                chk.lineTo(9.8, 17.2);
                chk.lineTo(19.2, 7.2);
                g2.draw(chk);
                break;
            }
            case SETTINGS: {
                // Clean 3-slider settings mark (more readable than small gear teeth)
                g2.draw(new Line2D.Double(4, 7, 20, 7));
                g2.draw(new Line2D.Double(4, 12, 20, 12));
                g2.draw(new Line2D.Double(4, 17, 20, 17));
                g2.fill(new Ellipse2D.Double(13.5, 5.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(6.5, 10.2, 3.6, 3.6));
                g2.fill(new Ellipse2D.Double(12.0, 15.2, 3.6, 3.6));
                break;
            }
            case PAPERCLIP: {
                Path2D clip = new Path2D.Double();
                clip.moveTo(19.5, 11.2);
                clip.lineTo(11.2, 19.5);
                clip.curveTo(8.5, 22.2, 4.2, 17.9, 6.9, 15.2);
                clip.lineTo(15.2, 6.9);
                clip.curveTo(17.1, 5.0, 20.0, 7.9, 18.1, 9.8);
                clip.lineTo(10.5, 17.4);
                clip.curveTo(9.4, 18.5, 7.8, 16.9, 8.9, 15.8);
                clip.lineTo(15.6, 9.1);
                g2.draw(clip);
                break;
            }
            case ZOOM_IN: {
                g2.draw(new Ellipse2D.Double(4, 4, 13, 13));
                g2.draw(new Line2D.Double(15.2, 15.2, 20, 20));
                g2.draw(new Line2D.Double(10.5, 7.5, 10.5, 13.5));
                g2.draw(new Line2D.Double(7.5, 10.5, 13.5, 10.5));
                break;
            }
            case ZOOM_OUT: {
                g2.draw(new Ellipse2D.Double(4, 4, 13, 13));
                g2.draw(new Line2D.Double(15.2, 15.2, 20, 20));
                g2.draw(new Line2D.Double(7.5, 10.5, 13.5, 10.5));
                break;
            }
        }

        g2.setTransform(old);
    }

    private static final class VectorIcon implements Icon {
        private final IconType type;
        private final int size;
        private final Color color;
        private final float strokeWidth;

        VectorIcon(IconType type, int size, Color color, float strokeWidth) {
            this.type = type;
            this.size = size;
            this.color = color;
            this.strokeWidth = strokeWidth;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            Color drawColor = (c != null && !c.isEnabled())
                    ? new Color(color.getRed(), color.getGreen(), color.getBlue(), 110)
                    : color;
            paintVector(g2, type, x, y, size, drawColor, strokeWidth);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    private static final class BadgedVectorIcon implements Icon {
        private final IconType type;
        private final int boxSize;
        private final int iconSize;
        private final Color fgColor;
        private final Color bgTint;
        private final int radius;

        BadgedVectorIcon(IconType type, int boxSize, int iconSize, Color fgColor, Color bgTint, int radius) {
            this.type = type;
            this.boxSize = boxSize;
            this.iconSize = iconSize;
            this.fgColor = fgColor;
            this.bgTint = bgTint;
            this.radius = radius;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgTint);
            g2.fillRoundRect(x, y, boxSize, boxSize, radius, radius);
            double offset = (boxSize - iconSize) / 2.0;
            paintVector(g2, type, x + offset, y + offset, iconSize, fgColor, Math.max(1.5f, iconSize / 11.0f));
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return boxSize;
        }

        @Override
        public int getIconHeight() {
            return boxSize;
        }
    }
}
