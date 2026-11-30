package program7;


import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class ButtonBounce extends JFrame
{
  //These are for the ball
  private int x_val = 20;
  private int y_val = 20;
  private int x_inc = 1;
  private int y_inc = 1;
  private int x_dir = 1;
  private int y_dir = 1;
  private int width = 30;
  private int height = 30;

  //These are for the animation thread
  private volatile boolean running = false;
  private Thread ballThread = null;

  private PaintPanel pp;
  private ControlPanel cp;
  private ButtonPanel bp;

  public ButtonBounce()
  {
    setLayout(new BorderLayout());
    this.setSize(700, 500);
    this.setTitle("Button Bounce");
    this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

    pp = new PaintPanel();
    add(pp, BorderLayout.CENTER);

    cp = new ControlPanel();
    add(cp, BorderLayout.EAST);

    bp = new ButtonPanel();
    add(bp, BorderLayout.SOUTH);

    setVisible(true);
  }

  public static void main(String[] args)
  {
    ButtonBounce buttonBounce = new ButtonBounce();
  }


  class PaintPanel extends JPanel
  {

    PaintPanel()
    {
      this.setBackground(Color.white);
      this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    }

    public void paintComponent(Graphics g)
    {
      super.paintComponent(g);
      g.setColor(Color.blue);
      g.fillOval(x_val, y_val, width, height);
    }

  }


  class ControlPanel extends JPanel
  {
    private JScrollBar x_bar;
    private JScrollBar y_bar;
    private JScrollBar width_bar;
    private JScrollBar height_bar;

    private JLabel x_label;
    private JLabel y_label;
    private JLabel width_label;
    private JLabel height_label;

    ControlPanel()
    {
      setLayout(new GridLayout(8, 1));
      this.setPreferredSize(new Dimension(200, 400));
      this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

      //JScrollBar(orientation, value, extent, min, max)
      //Usable values are min to (max - extent)
      x_bar = new JScrollBar(JScrollBar.HORIZONTAL, x_inc, 1, 0, 50);
      y_bar = new JScrollBar(JScrollBar.HORIZONTAL, y_inc, 1, 0, 50);
      width_bar = new JScrollBar(JScrollBar.HORIZONTAL, width, 1, 1, 100);
      height_bar = new JScrollBar(JScrollBar.HORIZONTAL, height, 1, 1, 100);

      x_label = new JLabel("X Speed: " + x_inc);
      y_label = new JLabel("Y Speed: " + y_inc);
      width_label = new JLabel("Width: " + width);
      height_label = new JLabel("Height: " + height);

      ScrollHandler sh = new ScrollHandler();
      x_bar.addAdjustmentListener(sh);
      y_bar.addAdjustmentListener(sh);
      width_bar.addAdjustmentListener(sh);
      height_bar.addAdjustmentListener(sh);

      add(x_label);
      add(x_bar);
      add(y_label);
      add(y_bar);
      add(width_label);
      add(width_bar);
      add(height_label);
      add(height_bar);
    }

    class ScrollHandler implements AdjustmentListener
    {
      public void adjustmentValueChanged(AdjustmentEvent e)
      {
        if (e.getSource() == x_bar)
        {
          x_inc = x_bar.getValue();
          x_label.setText("X Speed: " + x_inc);
        }
        else if (e.getSource() == y_bar)
        {
          y_inc = y_bar.getValue();
          y_label.setText("Y Speed: " + y_inc);
        }
        else if (e.getSource() == width_bar)
        {
          width = width_bar.getValue();
          width_label.setText("Width: " + width);
        }
        else if (e.getSource() == height_bar)
        {
          height = height_bar.getValue();
          height_label.setText("Height: " + height);
        }

        pp.repaint();
      }
    }

  }


  class ButtonPanel extends JPanel
  {
    private JButton start_button;
    private JButton stop_button;

    ButtonPanel()
    {
      start_button = new JButton("Start");
      stop_button = new JButton("Stop");

      ButtonHandler bh = new ButtonHandler();
      start_button.addActionListener(bh);
      stop_button.addActionListener(bh);

      add(start_button);
      add(stop_button);
      this.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
    }

    class ButtonHandler implements ActionListener
    {
      public void actionPerformed(ActionEvent e)
      {
        if (e.getSource() == start_button)
        {
          //Only start a new thread if one is not already running
          //The ball keeps its x_val/y_val so it starts where it stopped
          if (running == false)
          {
            running = true;
            ballThread = new Thread(new BallMover());
            ballThread.start();
          }
        }
        else if (e.getSource() == stop_button)
        {
          running = false;
        }
      }
    }

  }


  class BallMover implements Runnable
  {
    public void run()
    {
      while (running)
      {
        moveBall();
        pp.repaint();

        try
        {
          Thread.sleep(10);
        }
        catch(Exception e)
        {
          System.out.println(e.getMessage());
        }
      }
    }

    private void moveBall()
    {
      Dimension bounds = pp.getSize();

      x_val = x_val + (x_dir * x_inc);
      y_val = y_val + (y_dir * y_inc);

      //Collision with the left boundary
      if (x_val <= 0)
      {
        x_val = 0;
        x_dir = 1;
      }

      //Collision with the right boundary
      if (x_val + width >= bounds.width)
      {
        x_val = Math.max(0, bounds.width - width);
        x_dir = -1;
      }

      //Collision with the top boundary
      if (y_val <= 0)
      {
        y_val = 0;
        y_dir = 1;
      }

      //Collision with the bottom boundary
      if (y_val + height >= bounds.height)
      {
        y_val = Math.max(0, bounds.height - height);
        y_dir = -1;
      }
    }

  }


}
