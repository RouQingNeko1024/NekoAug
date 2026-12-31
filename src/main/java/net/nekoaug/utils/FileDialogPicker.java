package net.nekoaug.utils;

import java.awt.Frame;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.function.Consumer;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Opens a file chooser in its own always-on-top modal dialog.
 *
 * <p>The dialog is created on a daemon thread because the game runs on the
 * LWJGL thread; being always-on-top keeps it visible above the (GLFW) game
 * window. Callers must marshal the callback result back to the game thread
 * themselves.</p>
 */
public final class FileDialogPicker {
   private FileDialogPicker() {
   }

   public static void open(final String title, final String description, final String initialPath,
         final String[] extensions, final Consumer<String> callback) {
      Thread thread = new Thread(new Runnable() {
         @Override
         public void run() {
            try {
               SwingUtilities.invokeLater(new Runnable() {
                  @Override
                  public void run() {
                     try {
                        showDialog(title, description, initialPath, extensions, callback);
                     } catch (Throwable throwable) {
                        System.out.println("[NekoAug] file dialog failed: " + throwable);
                        throwable.printStackTrace();
                     }
                  }
               });
            } catch (Throwable throwable) {
               System.out.println("[NekoAug] file dialog thread failed: " + throwable);
            }
         }
      }, "NekoAug-FileDialog");
      thread.setDaemon(true);
      thread.start();
   }

   private static void showDialog(String title, String description, String initialPath, String[] extensions,
         final Consumer<String> callback) {
      final JFileChooser chooser = new JFileChooser();
      chooser.setDialogTitle(title);
      chooser.setFileSelectionMode(JFileChooser.FILES_ONLY);
      chooser.setAcceptAllFileFilterUsed(true);
      if (extensions != null && extensions.length > 0) {
         chooser.setFileFilter(new FileNameExtensionFilter(description, extensions));
      }

      if (initialPath != null && !initialPath.isEmpty()) {
         File file = new File(initialPath);
         File parent = file.getParentFile();
         if (parent != null && parent.isDirectory()) {
            chooser.setCurrentDirectory(parent);
            chooser.setSelectedFile(file);
         } else if (file.isDirectory()) {
            chooser.setCurrentDirectory(file);
         }
      }

      final JDialog dialog = new JDialog((Frame)null, title, true);
      dialog.setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
      dialog.setAlwaysOnTop(true);
      chooser.addActionListener(new ActionListener() {
         @Override
         public void actionPerformed(ActionEvent event) {
            String command = event.getActionCommand();
            if (JFileChooser.APPROVE_SELECTION.equals(command)) {
               File selected = chooser.getSelectedFile();
               System.out.println("[NekoAug] file dialog approved: " + selected);
               if (selected != null && callback != null) {
                  callback.accept(selected.getAbsolutePath());
               }
            } else if (JFileChooser.CANCEL_SELECTION.equals(command)) {
               System.out.println("[NekoAug] file dialog cancelled");
            }

            dialog.dispose();
         }
      });
      dialog.getContentPane().add(chooser);
      dialog.pack();
      dialog.setSize(Math.max(720, dialog.getWidth()), Math.max(480, dialog.getHeight()));
      dialog.setLocationRelativeTo(null);
      dialog.setVisible(true);
   }
}
