/*
gwLogViewer - a viewer to display and analyze well log data
This program module Copyright (C) 2006 G&W Systems Consulting Corp. 
and distributed by BHP Billiton Petroleum under license. 

This program is free software; you can redistribute it and/or modify it 
under the terms of the GNU General Public License Version 2 as as published 
by the Free Software Foundation.
 
This program is distributed in the hope that it will be useful, 
but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for 
more details.

You should have received a copy of the GNU General Public License along with 
this program; if not, write to the Free Software Foundation, Inc., 
51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
or visit the link http://www.gnu.org/licenses/gpl.txt.

To contact BHP Billiton about this software you can e-mail info@qiworkbench.org
or visit http://qiworkbench.org to learn more.
*/
package com.gwsys.welllog.view.projecttree;

import java.io.Serializable;

public class ProjectTreeCheckShotNodeObject implements Serializable{
	private static final long serialVersionUID = 1L;

	private String checkShotName;

    public boolean isDraged;

    /**
     * Constructor
     * @param checkShotName
     */
    public ProjectTreeCheckShotNodeObject(String checkShotName) {
		this.checkShotName = checkShotName.trim();
		isDraged = false;
	}

	/**
	 * Same as checkShotName name
	 */
	public String toString() {
		return checkShotName;
	}

	public String getCheckShotName() {
		return checkShotName;
	}

	public void setCheckShotName(String checkShotName) {
		this.checkShotName = checkShotName;
	}

	public boolean isDraged() {
		return isDraged;
	}

	public void setDraged(boolean isDraged) {
		this.isDraged = isDraged;
	}
	
}
