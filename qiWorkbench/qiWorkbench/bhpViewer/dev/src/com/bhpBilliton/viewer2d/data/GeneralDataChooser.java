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


package com.bhpBilliton.viewer2d.data;

import com.bhpBilliton.viewer2d.ui.OpenDataPanel;

/**
 * Title:        BHP Viewer <br><br>
 * Description:  The abstract data chooser. <br>
 *               Individual data adapter should implement its own data chooser
 *               implementing this interface, and be some kind of a dialog.
 *               The concrete implementation should have a constructor whith
 *               this signature: <br>
 *               (Frame parent, OpenDataPanel p) <br>
 *               BhpDataAdapterFactory will use this method to construct
 *               specific chooser by class reflection.
 *               The concrete implementation should also
 *               define a public static method with the following signature:<br>
 *               public static GeneralDataSource createDataSource(String dataName,
 *               String dataPath, Integer dataType)<br>
 *               This method will be used when a saved XML configuration file
 *               is opened and a data source needs to be created without an
 *               instance of the data chooser. The data type is defined in
 *               <code>{@link BhpLayer}</code>, the available values are:<br>
 *               BHP_DATA_TYPE_UNKNOWN, BHP_DATA_TYPE_SEISMIC, BHP_DATA_TYPE_MODEL,
 *               BHP_DATA_TYPE_EVENT. <br><br>
 * Copyright:    Copyright (c) 2001 <br>
 * Company:      BHP INT <br>
 * @author Synthia Kong
 * @version 1.0
 */

public interface GeneralDataChooser {
/*
    protected OpenDataPanel _opanel;

    //
    // * Creates the chooser.
    // * @param parent the Frame parent of the dialog.
    // * @param p the panel that will be used to display the selected data.
    //
    protected GeneralDataChooser(Frame parent, String title, OpenDataPanel p) {
        super(parent, title, true);
        _opanel = p;
    }
*/
    //public static GeneralDataSource createDataSource(String fname, String pathlist, Integer dtype);

    /**
     * This method should be implemented by subclasses to
     * specify the action once a data is selected to be opened.<br>
     * A typical implmentation will:<br>
     *  - find out the summary information about the selected dataset <br>
     *  - construct a data source object, which enherits
     *  <code>{@link GeneralDataSource}</code>, and initialize it <br>
     *  - hide the current dialog <br>
     *  - call OpenDataPanel.describeData(GeneralDataSource) <br>
     */
    public void openSelectedData();
    public void openSelectedData(String filename);
    public void setDataChooserVisible(boolean v);
}
