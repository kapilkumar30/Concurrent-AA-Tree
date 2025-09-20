#!/bin/bash
#PBS -l mem=64gb,nodes=k2n02:ppn=64,walltime=01:40:00
#PBS -m abe
#PBS -o outputs1/20K-gaussian.txt
#PBS -e errs1/20K-gaussian.txt
#!lscpu
//cd COT/
#!javac // you need to give java source file
echo "30-35-35"
echo "30-35-35" >> CAA_out.txt
        range=200000
        while [ $range -le 20000000 ]
        do
            n_th=1
            while [ $n_th -le 64 ]
            do
                iter=1
                while [ $iter -le 3 ]
                do
                    if [ $n_th -le 8 ]
                    then
                    java AA_Test $n_th $range 100000 50 30 65 >> CAA_out.txt
                    elif [ $n_th -le 64 ]
                    then
                    java AA_Test $n_th $range 100000 50 30 65 >> CAA_out.txt
                     fi
                ((iter=iter+1))
                done
           ((n_th=n_th*2))
           done
        ((range=range*10))
        done
echo "0-50-50"
echo "0-50-50" >> CAA_out.txt
        range=200000
        while [ $range -le 20000000 ]
        do
            n_th=1
            while [ $n_th -le 64 ]
            do
                iter=1
                while [ $iter -le 3 ]
                do
                    if [ $n_th -le 8 ]
                    then
                    java AA_Test $n_th $range 100000 50 0 50 >> CAA_out.txt
                    elif [ $n_th -le 64 ]
                    then
                    java AA_Test $n_th $range 100000 50 0 50 >> CAA_out.txt
                     fi
                ((iter=iter+1))
                done
           ((n_th=n_th*2))
           done
        ((range=range*10))
        done
echo "90-9-1"
echo "90-9-1" >> CAA_out.txt
        range=200000
        while [ $range -le 20000000 ]
        do
        	n_th=1
            while [ $n_th -le 64 ]
            do
				iter=1
            	while [ $iter -le 3 ]
            	do
					if [ $n_th -le 8 ]
                  	then
					 java AA_Test $n_th $range 100000 50 90 99 >> CAA_out.txt
                    elif [ $n_th -le 64 ]
                    then 
                    java AA_Test $n_th $range 100000 50 100 100 >> CAA_out.txt
                     fi
                ((iter=iter+1))
                done
           ((n_th=n_th*2))
           done
        ((range=range*10))
        done
echo "70-20-10"
echo "70-20-10" >> CAA_out.txt
        range=200000
        while [ $range -le 20000000 ]
        do
            n_th=1
            while [ $n_th -le 64 ]
            do
                iter=1
                while [ $iter -le 3 ]
                do
                    if [ $n_th -le 8 ]
                    then
                    java AA_Test $n_th $range 100000 50 70 90 >> CAA_out.txt
                    elif [ $n_th -le 64 ]
                    then
                    java AA_Test $n_th $range 100000 50 70 90 >> CAA_out.txt
                     fi
                ((iter=iter+1))
                done
           ((n_th=n_th*2))
           done
        ((range=range*10))
        done
echo "50-25-25"
echo "50-25-25" >> CAA_out.txt
        range=200000
        while [ $range -le 20000000 ]
        do
            n_th=1
            while [ $n_th -le 64 ]
            do
                iter=1
                while [ $iter -le 3 ]
                do
                    if [ $n_th -le 8 ]
                    then
                    java AA_Test $n_th $range 100000 50 50 75 >> CAA_out.txt
                    elif [ $n_th -le 64 ]
                    then
                    java AA_Test $n_th $range 100000 50 50 75 >> CAA_out.txt
                     fi
                ((iter=iter+1))
                done
           ((n_th=n_th*2))
           done
        ((range=range*10))
        done













