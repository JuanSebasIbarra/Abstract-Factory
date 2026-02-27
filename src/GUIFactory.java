package interfaces;

import interfaces.Window;
import interfaces.Button;
import interfaces.GUIFactory;




public interface GUIFactory {

    Window createWindow();
    Button createButton();
}