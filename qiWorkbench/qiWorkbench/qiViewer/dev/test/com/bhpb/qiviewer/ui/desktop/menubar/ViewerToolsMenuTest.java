/*
###########################################################################
# This program module Copyright (C) 2008 BHP Billiton Petroleum
#
# This library is free software; you can redistribute it and/or modify it
# under the terms of the GNU General Public License Version 2 as published
# by the Free Software Foundation.
#
# This program is distributed in the hope that it will be useful, but WITHOUT
# ANY WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
# FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more
# details.
#
# You should have received a copy of the GNU General Public License along
# with this program; if not, write to the Free Software Foundation, Inc.,
# 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA or visit the
# link http://www.gnu.org/licenses/gpl.txt.
#
# PLEASE NOTE:  One or more BHP Billiton patents or patent applications may
# cover this software or its use. BHP Billiton hereby grants a limited,
# personal, irrevocable, perpetual, royalty-free license under such patents
# but only for things you are allowed to do under the terms of the General
# Public License.  All other rights are expressly reserved.
#
# To contact BHP Billiton about this software you can e-mail
# info@qiworkbench.org or visit http://qiworkbench.org to learn more.
###########################################################################
*/
package com.bhpb.qiviewer.ui.desktop.menubar;

import com.bhpb.qiviewer.QiViewerSwingTestBase;
import com.bhpb.qiviewer.ui.*;
import com.bhpb.qiviewer.ui.desktop.menubar.file.MenuTest;
import com.bhpb.qiviewer.ui.movie.MovieDialog;
import java.util.logging.Logger;
import org.fest.swing.finder.WindowFinder;
import org.fest.swing.fixture.FrameFixture;
import org.fest.swing.fixture.JInternalFrameFixture;

import org.junit.After;
import org.junit.Before;

import org.junit.Test;

public class ViewerToolsMenuTest extends QiViewerSwingTestBase {
    private static final Logger logger = Logger.getLogger(MenuTest.class.toString());
    
    @Before
    @Override
    public void setUp() {
        super.setUp();
    }
    
    @After
    @Override
    public void tearDown() {
        super.tearDown();
    }
    
    @Test
    public void test_Viewer_ToolsMenuItems() {
        JInternalFrameFixture viewerDesktopFixture = new JInternalFrameFixture(getFrameFixture().robot, "QiViewerDesktop");
        
        selectMenuItem(viewerDesktopFixture, "Tools", "Movie ...");
        
        FrameFixture movieFrameFixture = WindowFinder.findFrame(MovieDialog.class).using(getFrameFixture().robot);
        selectMenuItem(movieFrameFixture, "File", "Close");
        
        
        selectMenuItem(viewerDesktopFixture, "Tools", "Snapshot");
        
        //Updating incorrect test case.  This action should be permitted and
        //does not show a MessageBox.  Based on the default Movie Capture settings,
        //it takes a snapshot of the entire qiViewer desktop.

        //closeMessageBoxWithOk();
    }
}