package dev.ftb.mods.ftblibrary.ui;

public abstract class Panel extends Widget {
   public Panel(Panel panel) {
      super(panel);
   }

   public java.util.List<Widget> getWidgets() {
      throw new AssertionError();
   }

   public void refreshWidgets() {
      throw new AssertionError();
   }

   public int getContentHeight() {
      throw new AssertionError();
   }

   public double getScrollX() {
      throw new AssertionError();
   }

   public void setScrollX(double scroll) {
      throw new AssertionError();
   }

   public double getScrollY() {
      throw new AssertionError();
   }
}
