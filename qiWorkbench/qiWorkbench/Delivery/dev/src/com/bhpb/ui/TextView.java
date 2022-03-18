/*
###########################################################################
# XMLEditor - an editor for creating and editing XML files based on an XML Schema.
# This program module Copyright (C) 2006  BHP Billiton Petroleum
#
# This program is free software; you can redistribute it and/or modify it
# under the terms of the GNU General Public License Version 2 as published
# by the Free Software Foundation.
#
# This program is distributed in the hope that it will be useful, but WITHOUT ANY
# WARRANTY; without even the implied warranty of MERCHANTABILITY or FITNESS
# FOR A PARTICULAR PURPOSE.  See the GNU General Public License for more
# details.
#
# You should have received a copy of the GNU General Public License along
# with this program; if not, write to the Free Software Foundation, Inc.,
# 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA or visit the
# link http://www.gnu.org/licenses/gpl.txt.
#
# To contact BHP Billiton about this software you can e-mail
# info@qiworkbench.org or visit http://qiworkbench.org to learn more.
###########################################################################
*/
package com.bhpb.ui;
import javax.swing.JTextArea;
import javax.swing.JScrollPane;

import com.bhpb.core.AgentDelegate;
import java.awt.BorderLayout;

public class TextView extends BasePane {
	private static final long serialVersionUID = 1L;
	String modelName;
	JTextArea   textArea;
	
	public TextView(AgentDelegate delegate) {
		super(delegate);
	}
	
	public void initPanel() {
		getBasePanel().add(createTextPane(), BorderLayout.CENTER);
	}
	
	public void manageObject(String action) {
		textArea.setText(delegate.toXmlString(modelName));
	}
	
	private JScrollPane createTextPane() {
		textArea = new JTextArea();
    	textArea.setEditable(false);
    	JScrollPane scrollPane = new JScrollPane(textArea);  
 	   return scrollPane;
    }


	public void setModelName(String modelName) {
		this.modelName = modelName;
	}


}
