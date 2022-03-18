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
package com.bhpb.geographics.controller;


import java.util.logging.Logger;

import com.bhpb.geographics.model.MoviePreferenceSettings;
import com.bhpb.geographics.model.MoviePreferenceSettings.CAPTURE_OPTION;
import com.bhpb.geographics.model.MoviePreferenceSettings.SAVE_OPTION;
import com.bhpb.geographics.ui.MoviePreferencePanel;

public class MoviePreferenceSettingsController extends AbstractEditorPanelController<MoviePreferenceSettings,MoviePreferencePanel> {

    private static final Logger logger =
            Logger.getLogger(MoviePreferenceSettingsController.class.toString());

    public MoviePreferenceSettingsController(MoviePreferenceSettings model, MoviePreferencePanel view) {
        super(model, view);
        view.setController(this);
    }

    public void run() {
        view.setSaveOption(model.getSaveOption());
        view.setCaptureOption(model.getCaptureOption());
        view.setTemplateFileName(model.getTemplateFileName());
        view.setFrameInterval(model.getFrameInterval());
    }
    
    public void setCaptureOption(CAPTURE_OPTION option){
        if (option == null) {
            return;
        }
        try {
            //model.setCaptureOption(CAPTURE_OPTION.valueOf(option));
            model.setCaptureOption(option);
        } catch (IllegalArgumentException iae) {
            logger.warning(iae.getMessage());
        }
    }

    public void setSaveOption(SAVE_OPTION option){
        if (option == null) {
            return;
        }
        try {
            //model.setSaveOption(SAVE_OPTION.valueOf(option));
            model.setSaveOption(option);
        } catch (IllegalArgumentException iae) {
            logger.warning(iae.getMessage());
        }
    }    
    public void setTemplateFileName(String path){
        model.setTemplateFileName(path);
    }

    public void setFrameInterval(int interval) {
        model.setFrameInterval(interval);
    }
}