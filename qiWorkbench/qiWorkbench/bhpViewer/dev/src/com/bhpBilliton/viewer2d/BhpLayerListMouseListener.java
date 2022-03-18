/*
bhpViewer - a 2D seismic viewer
This program module Copyright (C) Interactive Network Technologies 2006

The following is important information about the license which accompanies this copy of
the bhpViewer in either source code or executable versions (hereinafter the "Software").
The Software, which is owned by Interactive Network Technologies, Inc. ("INT")
is distributed pursuant to the terms of the GNU GPL v 2.0 ("GPL"), which can be found at
http://www.gnu.org/licenses/gpl.txt.
This program is distributed in the hope that it will be useful, but WITHOUT ANY WARRANTY;
without even the implied warranty of MERCHANTABILITY or FITNESS FOR A PARTICULAR
PURPOSE.  See the GNU General Public License for more details.
You should have received a copy of the GNU General Public License along with this program;
if not, write to the Free Software Foundation, Inc.,
51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
For a license to use the Software under conditions other than in a way compliant with the
GPL or the additional restrictions set forth in this license agreement or to purchase
support for the Software, please contact: Interactive Network Technologies, Inc.,
2901 Wilcrest, Suite 100, Houston, Texas 77042 <sales@int.com>

All licensees should note the following:

*        In order to compile and/or modify the source code versions of the Software,
a user may require one or more of INT's proprietary toolkits or libraries.
Although all modifications or derivative works based on the source code are governed by the
GPL, such toolkits are proprietary to INT, and a library license is required to make use of
such toolkits when making modifications or derivatives of the Software.
More information about obtaining such a license can be obtained by contacting sales@int.com.

*        Under agreement with INT, BHP Billiton Petroleum (Americas) Inc. or its designee
serves as the custodian ("Custodian") of the Software.  Licensees are encouraged to
submit modified versions of the Software to the Custodian at www.qiWorkbench.org.
This will allow the Custodian to consider integrating such revised versions into the
version of the Software it distributes. Doing so will foster future innovation
and overall development of the bhpViewer platform.  Notwithstanding the foregoing,
the Custodian is under no obligation to include modifications or revisions in future
distributions.

This program module may have been modified by BHP Billiton Petroleum,
G&W Systems Consulting Corp or other third parties, and such portions are licensed
under the GPL.
To contact BHP Billiton about this software you can e-mail info@qiworkbench.org or
visit http://qiworkbench.org to learn more.
*/


package com.bhpBilliton.viewer2d;

import java.awt.event.*;
import javax.swing.*;

import com.bhpBilliton.viewer2d.actions.*;
import com.bhpBilliton.viewer2d.ui.BhpSLayerPropertyDialog;


/**
 * Title:        BHP Viewer <br><br>
 * Description:  This mouse listener is attached to the
 *               <code>{@link BhpLayerList}</code> so
 *               that it can response to the mouse events. Currently, the
 *               actions include the following:<br>
 *               Popping up the property dialog of a layer if its
 *               entry in the BhpLayerList is double clicked. <br>
 *               Popping up a popped up menu for mouse right click. <br>
 *               Deselect if mouse clicks outside the list.
 *               <br><br>
 *
 * Copyright:    Copyright (c) 2001 <br>
 * Company:      BHP INT <br>
 * @author Synthia Kong
 * @version 1.0
 */

public class BhpLayerListMouseListener extends MouseAdapter {
    private BhpViewerBase _viewer;
    private BhpWindow _window;
    private BhpSLayerPropertyDialog _dialog;
    private JPopupMenu _popmenu;

    /**
     * Constructs a new instance.
     */
    public BhpLayerListMouseListener(BhpWindow window) {
        _window = window;
        _dialog = null;
        _popmenu = null;
        // save BhpViewerBase
        _viewer = _window.getBhpViewerBase();
    }

    /**
     * Handles the mouse click event.
     */
    public void mouseClicked(MouseEvent e) {
        if (SwingUtilities.isRightMouseButton(e)) {
            showPopupMenu(e);
        }
        else {
            BhpLayerList source = (BhpLayerList) e.getSource();
            int index = source.locationToIndex(e.getPoint());
            if (index < 0) {
                source.clearSelection();
                return;
            }
            else if (SwingUtilities.isLeftMouseButton(e) && e.getClickCount() >= 2) {
                showPropertyDialog(e);
            }
        }
    }

    private void showPopupMenu(MouseEvent e) {
        if (_popmenu == null) {
          //_viewer = (BhpViewerBase)(SwingUtilities.windowForComponent(_window));
            _popmenu = new JPopupMenu("");
            LayerPropertyAction lpAct = new LayerPropertyAction(_viewer);
            MovebackLayerAction mvAct = new MovebackLayerAction(_viewer);
            MoveupLayerAction   muAct = new MoveupLayerAction(_viewer);
            HideLayerAction     hlAct = new HideLayerAction(_viewer,"");
            ShowLayerAction     slAct = new ShowLayerAction(_viewer,"");
            DeleteLayerAction   dlAct = new DeleteLayerAction(_viewer);
            lpAct.addMenuItem(_popmenu, null);
            mvAct.addMenuItem(_popmenu, null);
            muAct.addMenuItem(_popmenu, null);
            hlAct.addMenuItem(_popmenu, null);
            slAct.addMenuItem(_popmenu, null);
            dlAct.addMenuItem(_popmenu, null);
        }

        if (_popmenu != null) {
            _popmenu.show(e.getComponent(), e.getX(), e.getY());
        }
    }

    private void showPropertyDialog(MouseEvent e) {
        if (_dialog == null) {
          //_viewer = (BhpViewerBase)(SwingUtilities.windowForComponent(_window));
            _dialog = new BhpSLayerPropertyDialog(_viewer);
            _dialog.pack();
            _dialog.setSize(750, 500);
        }

        BhpLayerList source = (BhpLayerList) e.getSource();
        int index = source.locationToIndex(e.getPoint());
        source.setSelectedIndex(index);

        BhpLayer layer = _window.getSelectedLayer();
        if (layer == null) return;
        if (_dialog.isVisible()) _dialog.setVisible(false);
        _dialog.initWithLayer(layer, _window);
        _dialog.setVisible(true);
    }
}
