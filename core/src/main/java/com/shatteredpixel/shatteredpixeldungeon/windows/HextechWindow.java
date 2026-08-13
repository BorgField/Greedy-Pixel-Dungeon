package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.custom.dict.HeroStat;
import com.shatteredpixel.shatteredpixeldungeon.custom.messages.M;
import com.shatteredpixel.shatteredpixeldungeon.scenes.PixelScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.watabou.input.KeyEvent;
import com.watabou.noosa.Camera;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.ui.Component;
import com.watabou.utils.Point;

public abstract class HextechWindow extends Window {

    protected TechPanel[] panels;
    protected int panelGap = 1;
    protected int edgeMargin = 0;
    protected final int panelCount;
    private static final int MAX_COLS = 3;

    protected static final int TITLE_COLOR = 0xFFD700;

    protected RenderedTextBlock title;
    protected int titleHeight = 24;

    public HextechWindow(int width, int height, int count) {
        super(width, height, createHextechChrome());
        this.panelCount = Math.max(1, Math.min(count, 4));
        panels = new TechPanel[panelCount];
        for (int i = 0; i < panelCount; i++) {
            panels[i] = new TechPanel();
            add(panels[i]);
        }
        createTitle();
        layoutPanels();
        createContent();
        // 内容添加后刷新面板相机，确保子元素正确渲染
        for (TechPanel p : panels) p.refreshContentCamera();
    }

    public HextechWindow(int count) {
        this((int) (PixelScene.uiCamera.width * 0.9f),
                (int) (PixelScene.uiCamera.height * 0.75f), count);
    }

    public HextechWindow() {
        this(4);
    }

    public HextechWindow(int width, int height) {
        this(width, height, 4);
    }

    private static NinePatch createHextechChrome() {
        return Chrome.get(Chrome.Type.WINDOW);
    }

    /** 居中标题（默认"海克斯强化"，可覆写文本或设 null 隐藏） */
    protected void createTitle() {
        title = PixelScene.renderTextBlock(M.L(HeroStat.class, "hex_entry"), 8);
        title.hardlight(TITLE_COLOR);
        title.maxWidth(width - 2 * edgeMargin);
        title.setPos((width - title.width()) / 2, edgeMargin + 2);
        PixelScene.align(title);
        add(title);
        titleHeight = (int) title.height() + 6;
    }

    protected void layoutPanels() {
        int innerW = width;
        int innerH = height;
        if (panelCount <= 0) return;

        int availW = innerW - 2 * edgeMargin;
        int availH = innerH - 2 * edgeMargin - titleHeight;

        // 默认面板宽度（假设一行排满 MAX_COLS 时的等宽）
        int maxCols = Math.min(MAX_COLS, panelCount);
        int defaultW = Math.max(30, (availW - (maxCols - 1) * panelGap) / maxCols);

        // ---- 第一遍：查询每个面板的期望宽度，贪心分行 ----
        int[] desiredWidths = new int[panelCount];
        int[] rowOf = new int[panelCount];
        int totalRows = assignRows(desiredWidths, rowOf, defaultW, availW);

        // ---- 计算每行实际高度（取该行中最高面板的自定义高度）----
        int defaultH = Math.max(30, (availH - (totalRows - 1) * panelGap) / totalRows);
        float[] rowH = new float[totalRows];
        for (int i = 0; i < panelCount; i++) {
            int r = rowOf[i];
            int ch = getPanelHeight(i, defaultH);
            if (ch > rowH[r]) rowH[r] = ch;
        }

        // ---- 第二遍：按行定位面板 ----
        // 统计每行有几个面板
        int[] countInRow = new int[totalRows];
        for (int i = 0; i < panelCount; i++) countInRow[rowOf[i]]++;

        float curY = edgeMargin + titleHeight;
        int idx = 0;
        for (int r = 0; r < totalRows; r++) {
            int cnt = countInRow[r];
            // 该行可用宽度（去掉间隙）
            float rowAvailW = availW - (cnt - 1) * panelGap;
            // 该行面板已声明的宽度之和
            float usedW = 0;
            for (int j = idx; j < idx + cnt; j++) usedW += desiredWidths[j];
            // 剩余空间在等宽面板间均分
            float extra = Math.max(0, rowAvailW - usedW);
            int defaultCnt = 0;
            for (int j = idx; j < idx + cnt; j++) {
                if (desiredWidths[j] == defaultW) defaultCnt++;
            }
            float bonusPerDefault = (defaultCnt > 0) ? extra / defaultCnt : 0;

            float curX = edgeMargin;
            for (int j = idx; j < idx + cnt; j++) {
                float pw;
                if (desiredWidths[j] == defaultW) {
                    pw = desiredWidths[j] + bonusPerDefault;
                } else {
                    pw = desiredWidths[j];
                }
                panels[j].setRect(curX, curY, (int) pw, (int) rowH[r]);
                curX += pw + panelGap;
            }
            curY += rowH[r] + panelGap;
            idx += cnt;
        }
    }

    /**
     * 贪心流式分行：依次将面板放入当前行，放不下则换行。
     * 每行至少放一个面板（即使单独一个就超出可用宽度）。
     *
     * @return 总行数
     */
    private int assignRows(int[] desiredWidths, int[] rowOf, int defaultW, int availW) {
        int row = 0;
        float usedInRow = 0;

        for (int i = 0; i < panelCount; i++) {
            int pw = getPanelWidth(i, defaultW);
            desiredWidths[i] = pw;

            float needed = (usedInRow > 0 ? panelGap : 0) + pw;
            if (usedInRow > 0 && usedInRow + needed > availW) {
                // 当前行放不下，换行
                row++;
                usedInRow = 0;
            }
            rowOf[i] = row;
            usedInRow += (usedInRow > 0 ? panelGap : 0) + pw;
        }
        return row + 1;
    }

    protected int getPanelWidth(int index, int defaultWidth) { return defaultWidth; }
    protected int getPanelHeight(int index, int defaultHeight) { return defaultHeight; }

    public void relayout() {
        layoutPanels();
        for (TechPanel p : panels) p.refreshContentCamera();
        if (title != null) {
            title.maxWidth(width - 2 * edgeMargin);
            title.setPos((width - title.width()) / 2, edgeMargin + 2);
            PixelScene.align(title);
        }
    }

    @Override
    public void resize(int w, int h) {
        super.resize(w, h);
        relayout();
    }

    @Override
    public void destroy() {
        // 先清理所有 TechPanel 的内容相机，防止残留 Camera 阻塞渲染
        if (panels != null) {
            for (TechPanel p : panels) {
                if (p != null) p.destroyContentCamera();
            }
        }
        // 先显式清理 Window 自身注册的 Camera 和 KeyListener，
        // 确保即使后续 super.destroy() 成员销毁链抛异常也不会泄漏
        Camera.remove( camera );
        KeyEvent.removeKeyListener( this );
        super.destroy();
    }

    protected abstract void createContent();

    public TechPanel getPanel(int index) {
        if (index >= 0 && index < panels.length) return panels[index];
        return null;
    }

    // ------------------ 海克斯科技风格辅助方法 ------------------
    public static final int HEX_GOLD = 0xFFD700;
    public static final int HEX_BLUE = 0x00BFFF;

    /**
     * 科技风格面板，内部 content 使用独立 Camera，
     * 子元素只需使用局部坐标（0,0 = 内容区左上角），自动跟随面板位置。
     */
    public class TechPanel extends Component {
        private NinePatch bg;
        private Component content;
        private Camera contentCam;

        public TechPanel() {
            super();
            bg = Chrome.get(Chrome.Type.TOAST_TR);
            add(bg);

            content = new Component();
            add(content);
        }

        @Override
        protected void layout() {
            super.layout();
            bg.x = x;
            bg.y = y;
            bg.size(width, height);

            // content 固定在 (0,0) 局部坐标，由独立 Camera 定位到面板位置
            content.setPos(0, 0);
            content.setSize(width - 4, height - 4);

            refreshContentCamera();
        }

        /**
         * 刷新内容相机的位置和尺寸，使局部坐标自动映射到面板在屏幕上的正确位置。
         */
        void refreshContentCamera() {
            if (contentCam == null) {
                contentCam = new Camera(0, 0, 1, 1, PixelScene.defaultZoom);
                Camera.add(contentCam);
                content.camera = contentCam;
            }
            // 将面板内容区的局部坐标原点映射到屏幕正确位置
            Point screenPos = camera().cameraToScreen(x + 2, y + 2);
            contentCam.x = screenPos.x;
            contentCam.y = screenPos.y;
            contentCam.resize((int) (width - 4), (int) (height - 4));
            contentCam.scroll.set(0, 0);
        }

        /** 显式清理内容相机，供父类 destroy 提前调用 */
        void destroyContentCamera() {
            if (contentCam != null) {
                Camera.remove(contentCam);
                contentCam = null;
            }
        }

        /** 清空并重建内容区（销毁旧子元素以释放事件监听），保留背景与相机 */
        public void resetContent() {
            if (content != null) {
                content.destroy();
                remove(content);
            }
            content = new Component();
            add(content);
            content.setPos(0, 0);
            content.setSize(width - 4, height - 4);
            content.camera = contentCam;
            refreshContentCamera();
        }

        @Override
        public void destroy() {
            destroyContentCamera();
            super.destroy();
        }

        public Component content() {
            return content;
        }
    }
}