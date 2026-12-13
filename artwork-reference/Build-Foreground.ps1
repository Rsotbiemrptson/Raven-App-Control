$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$refs=@('System.Drawing.Common','System.Drawing.Primitives',(Join-Path $PSHOME 'System.Private.Windows.Core.dll'),(Join-Path $PSHOME 'System.Private.Windows.GdiPlus.dll'))
Add-Type -ReferencedAssemblies $refs -TypeDefinition @"
using System;using System.Drawing;using System.Drawing.Imaging;using System.Drawing.Drawing2D;
public static class ForegroundExport {
 public static void Build(string root,string target){
 using(var raven=new Bitmap(root+"/approved-template/raven-cutout.png"))
 using(var mask=new Bitmap(root+"/approved-template/feather-mask.png"))
 using(var launcher=new Bitmap(root+"/approved-template/raven-app-control.png"))
 using(var symbol=new Bitmap(root+"/power-symbol.png")){
 for(int y=0;y<raven.Height;y++)for(int x=0;x<raven.Width;x++)if(mask.GetPixel(x,y).A>0)raven.SetPixel(x,y,launcher.GetPixel(x,y));
 using(var g=Graphics.FromImage(raven)){g.InterpolationMode=InterpolationMode.HighQualityBicubic;g.DrawImage(symbol,new Rectangle(515,710,340,280));}
 raven.Save(target,ImageFormat.Png);
 }}}
"@
[ForegroundExport]::Build($PSScriptRoot,(Join-Path (Split-Path $PSScriptRoot) 'res/drawable-nodpi/raven_foreground.png'))