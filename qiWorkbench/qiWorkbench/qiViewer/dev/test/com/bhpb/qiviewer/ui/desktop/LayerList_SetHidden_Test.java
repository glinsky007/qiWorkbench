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
package com.bhpb.qiviewer.ui.desktop;

import com.bhpb.geographics.controller.LayerProperties;
import com.bhpb.geographics.model.Layer;
import com.bhpb.qiviewer.adapter.geoio.GeoIODirector;
import com.bhpb.qiviewer.adapter.geoio.GeoIOTransactionResult;
import com.bhpb.qiviewer.ui.desktop.menubar.file.*;
import com.bhpb.qiviewer.QiViewerSwingTestBase;
import com.bhpb.qiworkbench.compAPI.QIWConstants;
import java.util.logging.Logger;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;

public class LayerList_SetHidden_Test extends QiViewerSwingTestBase {

    private static final Logger logger = Logger.getLogger(MenuTest.class.toString());
    private static final String TEST_BHPSU_FILE_NAME = "/scratch/qiProjects/demo/datasets/gathers.dat";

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

    private GeoIOTransactionResult openWindow(GeoIODirector geoIODirector, String fileName) {
        return addLayer(geoIODirector, fileName, QIWConstants.OPEN_WINDOW);
    }

    private GeoIOTransactionResult addLayer(GeoIODirector geoIODirector, String fileName) {
        return addLayer(geoIODirector, fileName, QIWConstants.ADD_LAYER);
    }

    private GeoIOTransactionResult addLayer(GeoIODirector geoIODirector, String fileName, String ACTION) {
        LayerProperties layerProps = geoIODirector.readLayerProperties(TEST_BHPSU_FILE_NAME);
        GeoIOTransactionResult result = geoIODirector.readData(layerProps, ACTION, false, true);
        if (result.isErrorCondition()) {
            fail("Result of issueGeoIOread was failure: " + result.getErrorMsg());
        }
        return result;
    }

    @Test
    public void test_Setting_Viewer_And_Window_Properties() {
        logger.info("Creating geoIOdirector.");
        GeoIODirector geoIODirector = new GeoIODirector(agent);

        //load first layer
        GeoIOTransactionResult result = openWindow(geoIODirector, TEST_BHPSU_FILE_NAME);
        String winID = result.getWindowID();
        assertNotNull(winID);
        String layerID = result.getLayerID();
        assertNotNull(layerID);
        
        Layer layer = agent.getValidLayer(layerID);
        layer.isHidden();
        
        agent.setHidden(layerID, true);
        assertTrue("Layer should be hidden but is not.", layer.isHidden());
        
        agent.setHidden(layerID, false);
        assertFalse("Layer should no longer be hidden, but is.", layer.isHidden());
    }
}