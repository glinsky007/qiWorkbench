//
// gw2DLib - a devkit for a 2D seismic viewer
// This program module Copyright (C) 2006 G&W Systems Consulting Corp. 
// and distributed by BHP Billiton Petroleum under license. 
//
// This program is free software; you can redistribute it and/or modify it 
// under the terms of the GNU General Public License Version 2 as as published 
// by the Free Software Foundation.
// 
// This program is distributed in the hope that it will be useful, 
// but WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
// or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU General Public License for 
// more details.
// 
// You should have received a copy of the GNU General Public License along with 
// this program; if not, write to the Free Software Foundation, Inc., 
// 51 Franklin Street, Fifth Floor, Boston, MA 02110-1301, USA.
// or visit the link http://www.gnu.org/licenses/gpl.txt.
//
// To contact BHP Billiton about this software you can e-mail info@qiworkbench.org
// or visit http://qiworkbench.org to learn more.
// 
package com.gwsys.gw2d.view;

import java.awt.Dimension;
import java.awt.Point;

import com.gwsys.gw2d.util.Transform2D;

/**
 * This interface defines the API for all visuable components.
 * 
 * @author Hua
 */
public interface Visuable {

	/**
	 * Returns the view position of the component.
	 *
	 * @return the view position of component
	 */
	public Point getViewPosition();

	/**
	 * Returns the visible amount of scrollable part of component.
	 *
	 * @return the visible amount of scrollable part of component.
	 */
	public Dimension getVisibleAmount();

	/**
	 * Returns the size of scrollable part of component.
	 *
	 * @return the size of scrollable part of component.
	 */
	public Dimension getScrollableAmount();

	/**
	 * Scales the view from given specified point.
	 *
	 * @param x       the x coordinate in user coordinate system.
	 * @param y       the y coordinate in user coordinate system.
	 * @param xScale  the scale factor in x direction. 
	 * @param yScale  the scale factor in y direction. 
	 */
	public void scaleTo(double x, double y, double xScale, double yScale);

	/**
	 * Repaints this component.
	 *
	 */
	public void repaint();
	
	/**
	 * Retrive the transform.
	 * @return Transform2D
	 */
	public Transform2D getTransformation();
	
	/**
	 * Sets a new transform
	 * @param trans Transform2D
	 */
	public void setTransformation(Transform2D trans);
}