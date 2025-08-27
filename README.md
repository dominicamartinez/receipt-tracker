# receipt-tracker
Receipt tracker/manager/logger/whatever you want to call it

I just wanted a simple app on my phone that I can enter in grocery receipts from the store and avoid a pile of receipts under the magnets on my refrigerator.

My plan is to save up a bunch on my phone and then offload them all at once in CSV format into a spreadsheet I keep around for 
seeing how much is being spent on groceries over time.

There are a few things to note about this program that is done for my purposes and how I use it:
1. The UI is just a simple calculator-like layout not giving too much flexibility to do much seeing as it's sole purpose is for tracking receipts. 
2. The values in the spinner (drop-down) are just hard-coded in with no flexibility to changing them within the program itself but 
should be changed through the code if necessary
3. The output file is found in the Downloads folder. I chose this way since it is easily accessible and known folder but also 
because it does not require extra permissions to be granted to the app...keeping it minimal.
4. No numerical error checking on the value getting stored, so entering something like 44.99387337 for a monetary value would not be prevented.