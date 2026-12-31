package net.nekoaug.cosmetics.molang.functions;


import net.nekoaug.cosmetics.molang.ast.MolangValue;
public class SinDegreesFunction extends MolangFunction {

   @Override
   public double get() {
      return Math.sin(this.getArg((byte)0) / 180.0 * Math.PI);
   }

   @Override
   public int getRequiredArguments() {
      return 1;
   }

   public SinDegreesFunction(MolangValue[] molangValues, String str) throws Exception {
       super(molangValues, str);
   }
}
