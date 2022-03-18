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
package com.bhpb.geographics.controller.window;

import com.bhpb.geographics.controller.AbstractEditorPanelController;
import com.bhpb.geographics.model.window.AnnotationProperties;
import com.bhpb.geographics.model.window.AnnotationProperties.LABEL_FLAG;
import com.bhpb.geographics.ui.window.AnnotationPropertiesPanel;
import com.bhpb.qiworkbench.util.StringValidator;
import com.bhpb.qiworkbench.util.StringValidator.TYPE;
import com.bhpb.qiworkbench.util.ValidatorResult;
import javax.swing.JComponent;

public class AnnotationPropertiesController<T extends Object, U extends JComponent>
        extends AbstractEditorPanelController<AnnotationProperties, AnnotationPropertiesPanel> {

    public AnnotationPropertiesController(AnnotationProperties model, AnnotationPropertiesPanel view) {
        super(model, view);
    }

    public void run() {
        view.setController(this);
        view.setAngle(model.getAngle());
        view.setMinLabelSpace(model.getMinLabelSpace());
        view.setLabelFlag(model.getLabelFlag());
        view.setLabelLimit(model.getLabelLimit());
        view.setShowLines(model.isShowLines());
    }

    //getters and setters which wrap model accessors and are used by the GUI go here
    public void setShowLines(boolean showLines) {
        model.setShowLines(showLines);
    }

    public void setLabelFlag(LABEL_FLAG labelFlag) {
        model.setLabelFlag(labelFlag);
    }

    public void setAngle(String angleString) {
        ValidatorResult validatorResult = StringValidator.validate(angleString, TYPE.DOUBLE);
        if (validatorResult.isValid()) {
            model.setAngle(Double.valueOf(angleString));
        } else {
            view.showValidationFailure(validatorResult.getReason());
        }
    }

    public void setMinLabelSpace(String minSpaceString) {
        ValidatorResult validatorResult = StringValidator.validate(minSpaceString, TYPE.DOUBLE);
        if (validatorResult.isValid()) {
            model.setMinLabelSpace(Double.valueOf(minSpaceString));
        } else {
            view.showValidationFailure(validatorResult.getReason());
        }
    }

    public void setLabelLimit(String labelLimitString) {
        ValidatorResult validatorResult = StringValidator.validate(labelLimitString, TYPE.DOUBLE);
        if (validatorResult.isValid()) {
            model.setLabelLimit(Double.valueOf(labelLimitString));
        } else {
            view.showValidationFailure(validatorResult.getReason());
        }
    }
}