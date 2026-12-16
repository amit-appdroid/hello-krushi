

var CropDocId = localStorage.getItem("CropDocId");
console.log(CropDocId);


var pagestatus = 0;
var paginationIndex = 0;
var tempcoll = [];
var orginalcollection = [];
var lastVisible;

var CropQuery = firebase.firestore().collection('CropManagement').doc(CropDocId);

document.getElementById('NoProduct').classList.remove('d-none');
document.getElementById('renderPestData').classList.add('d-none');
document.getElementById('renderCropInfo').classList.add('d-none');

$(document).ready(function () {
    if (CropDocId) {
        CropQuery = firebase.firestore().collection('CropManagement').doc(CropDocId);
        firebase.firestore().collection('CropManagement').doc(CropDocId).get().then((doc) => {
            if (doc.exists) {
                $("#renderCropInfo").html(`
                    <div class="d-flex align-items-center justify-content-end" >
                        <h4 class="text-drone-title mt-2 mb-2 mx-2">${doc.data().cropName}</h4>
                        <img src="${doc.data().cropImage}" style="width: 50px; height: 50px; border-radius: 100%; object-fit: cover;" class="card-img" alt="${doc.data().cropName}" />
                    </div>
                `);

                document.getElementById('renderCropName').innerHTML = `Crop Name : <span class="text-success" >${doc.data().cropName}</span>`;
            }
        })
    } else {
        window.location.href = './crops.html';
    }

})

function renderPestManagementColletion() {

    pagestatus = 0;
    paginationIndex = 0;
    tempcoll = [];
    orginalcollection = [];
    lastVisible = null;

    CropQuery.collection("PestManagment").limit(4).get().then((querySnapshot) => {
        lastVisible = querySnapshot.docs[querySnapshot.size - 1];
        querySnapshot.forEach((doc) => {
            tempcoll.push({
                id: doc.id,
                ...doc.data()
            })
        })
    }).then(() => {
        console.log(tempcoll.length)
        if (tempcoll.length > 0) {
            document.getElementById('NoProduct').classList.add('d-none');
            document.getElementById('renderPestData').classList.remove('d-none');
            document.getElementById('renderCropInfo').classList.remove('d-none');
            orginalcollection[pagestatus] = tempcoll;
            $("#renderPestData").empty();
            renderPestManagement(orginalcollection, pagestatus);

        } else {
            document.getElementById('NoProduct').classList.remove('d-none');
            document.getElementById('renderPestData').classList.add('d-none');
            document.getElementById('renderCropInfo').classList.remove('d-none');
        }
    })
};
renderPestManagementColletion();

function renderPestManagement(originalCollection, pageStatus) {
    // Clear previous content
    originalCollection[pageStatus].forEach((data) => {
        // Append the card HTML to the renderPestData element
        $("#renderPestData").append(`
            <div class="col-12 col-sm-12 col-lg-4 col-xl-4 col-md-6 p-1" id="pestDoc-${data.id}">
                <div class="card border-1 shadow-none rounded-0">
                    <div>
                        <button class="btn btn-sm m-1 btn-danger border-0 rounded-0 shadow-none" type="button" onclick="clickToDeletePest('${data.id}')" >
                            <i class="fas fa-trash fa-sm"></i> Delete
                        </button>
                        <button class="btn btn-sm m-1 btn-success border-0 rounded-0 shadow-none" type="button" onclick="clickToEditPest('${data.id}')" >
                            <i class="fas fa-eye fa-sm"></i> Edit
                        </button>
                    </div>
                    <div class="card-body">
                        <h3 class="text-center text-drone-title">${data.pestName}</h3>
                        <img src="${data.pestImage}" style="object-fit: cover; width: 100%; height: 150px;" class="card-img rounded" alt="${data.pestName}" />
                        <table class="table table-borderless">
                            <tr>
                                <th>Pesticides</th>
                                <td>
                                    <div class="desc-drone">${data.pesticides}</div>
                                </td>
                            </tr>
                            <tr>
                                <th>Prevention</th>
                                <td>
                                    <div class="desc-drone">${data.prevention}</div>
                                </td>
                            </tr>
                        </table>
                    </div>
                </div>
            </div>
        `);
    });
}


function uploadCropImages(value, preview) {
    
    if (value === 'addpestField') {
        const ref = firebase.storage().ref();
        const fileInput = document.getElementById("addpestField");
        const file = fileInput.files[0];
        if (file) {
            const contentType = file.type;
            document.getElementById(preview).src = 'https://i.gifer.com/origin/34/34338d26023e5515f6cc8969aa027bca.gif';
            if (contentType.startsWith("image/")) {
                const name = file.name;
                const metadata = {
                    contentType: contentType
                };

                const task = ref.child(`Crops/` + name).put(file, metadata);

                task
                    .then(snapshot => snapshot.ref.getDownloadURL())
                    .then((url) => {
                        console.log(url);
                        document.getElementById(preview).src = url;
                    })
                    .catch((error) => {
                        swal(error.message);
                    });
            } else {
                swal("Please upload a valid image file");
            }
        } else {
            swal("Please upload a file");
        }
    }
}


function nextPage() {
    CropQuery.startAfter(lastVisible).limit(4)
        .get().then((querySnapshot) => {
            if (querySnapshot.size === 0) {
                document.getElementById('NextBt').disabled = true;
                swal("There is no data is available");
                return;
            }
            else {
                paginationIndex++;
                pagestatus++;
                $("#renderPestData").empty();
                lastVisible = querySnapshot.docs[querySnapshot.size - 1];
                querySnapshot.forEach((doc) => {
                    tempcoll.push({
                        id: doc.id,
                        ...doc.data()
                    });
                })
                orginalcollection[pagestatus] = tempcoll;
                console.log(orginalcollection, pagestatus);
                renderPestManagement(orginalcollection, pagestatus)
            }
        });
}



function clickToDeletePest(id) {
    console.log(id);
    swal({
        title: "Are you sure?",
        text: "Do you want to Delete this document",
        icon: "warning",
        buttons: !0,
        dangerMode: !0
    }).then(n => {
        n && firebase.firestore().collection('CropManagement').doc(CropDocId).collection('PestManagment').doc(id).delete()
            .then(function () {
                let subsWrapper = document.getElementById(`pestDoc-${id}`)
                subsWrapper.remove();
                swal("Successfull", "Document Deleted ", "success")
            }).catch(function (e) {
                console.error("Error removing document: ", e)
            })
    })
}


function clickToEditPest(pestid) {
    $("#updatepest").modal('show');

    var pestTitle = document.getElementById('pestTitle');
    var addprevention = document.getElementById('addprevention');
    var addpesticides = document.getElementById('addpesticides');
    var addpestpreview = document.getElementById('addpestpreview');

    // firebase.firestore().collection('CropManagement').doc(CropDocId).get().then((doc) => {
        //     if (doc.exists) {

        //         document.getElementById('renderCropName').innerHTML = `Crop Name : <span class="text-success" >${doc.data().cropName}</span>`;

        //     } else {
        //         console.log("No data founded")
        //     }
        // }).catch((error) => {
        //     swal("Opps :-)", error.message, "warning")
        // })

        firebase.firestore().collection('CropManagement').doc(CropDocId).collection('PestManagment').doc(pestid).get().then((doc) => {
            console.log(doc.data());
            pestTitle.value = doc.data().pestName;
            addprevention.value = doc.data().prevention;
            addpesticides.value = doc.data().pesticides;
            addpestpreview.src = doc.data().pestImage;
        })


        $("#UpdatePestCropData").on('click', function () {
            console.log($(this).html());
            var pestTitle = document.getElementById('pestTitle');
            var addprevention = document.getElementById('addprevention');
            var addpesticides = document.getElementById('addpesticides');
            var addpestpreview = document.getElementById('addpestpreview');

            if (
                pestTitle.value !== '' &&
                addprevention.value !== '' &&
                addpesticides.value !== '' &&
                addpestpreview.src !== ('' || 'https://static.thenounproject.com/png/1231030-200.png')
            ) {

                $(this).html('<i class="fas fa-spinner fa-spin fa-sm"></i>');

                firebase.firestore().collection('CropManagement').doc(CropDocId).collection('PestManagment').doc(pestid).update({
                    pestImage: addpestpreview.src,
                    pestName: pestTitle.value,
                    pesticides: addpesticides.value,
                    prevention: addprevention.value
                }).then(() => {
                    swal("Successfully..!", "Pest document updated successfully..", "success").then(() => {
                        $("#updatepest").modal('hide');
                        addpestpreview.src = 'https://static.thenounproject.com/png/1231030-200.png';
                        pestTitle.value = '';
                        addpesticides.value = '';
                        addprevention.value = '';
                        $(this).html('Update Pest');
                    })
                })

            } else {
                if (addpestpreview.value === ('' || 'https://static.thenounproject.com/png/1231030-200.png')) {
                    document.querySelector('.add-pest-image').classList.remove('d-none');
                } else {
                    document.querySelector('.add-pest-image').classList.add('d-none');
                }
                if (addpesticides.value === '') {
                    document.querySelector('.add-pest-desc').classList.remove('d-none');
                } else {
                    document.querySelector('.add-pest-desc').classList.add('d-none');
                }
                if (addprevention.value === '') {
                    document.querySelector('.add-pest-prev').classList.remove('d-none');
                } else {
                    document.querySelector('.add-pest-prev').classList.add('d-none');
                }
                if (pestTitle.value === '') {
                    document.querySelector('.add-pest-name').classList.remove('d-none');
                } else {
                    document.querySelector('.add-pest-name').classList.add('d-none');
                }
            }
        })

    }
